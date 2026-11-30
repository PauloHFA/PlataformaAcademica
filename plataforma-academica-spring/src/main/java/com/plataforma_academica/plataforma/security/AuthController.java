package com.plataforma_academica.plataforma.security;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.service.UsuarioService;

/**
 * Endpoints auxiliares de autenticação: troca segura de código OAuth2 por JWT e inspeção de sessão.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final OAuth2ExchangeCodeService exchangeCodeService;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthController(
            OAuth2ExchangeCodeService exchangeCodeService,
            UsuarioService usuarioService,
            JwtService jwtService) {
        this.exchangeCodeService = exchangeCodeService;
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    public record OAuth2ExchangeRequest(String code) {
    }

    @PostMapping("/oauth2/exchange")
    public ResponseEntity<?> exchangeOAuth2Code(@RequestBody OAuth2ExchangeRequest request) {
        if (request == null || request.code() == null || request.code().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Código OAuth2 obrigatório"));
        }

        Optional<UUID> userIdOpt = exchangeCodeService.consumeCode(request.code());
        if (userIdOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Código OAuth2 inválido ou expirado"));
        }

        Usuario usuario = usuarioService.buscarPorId(userIdOpt.get());
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuário não encontrado"));
        }

        List<String> roles = jwtService.resolveRoles(usuario);
        String token = jwtService.generateToken(usuario);
        return ResponseEntity.ok(AuthResponseDTO.from(usuario, token, jwtService.getExpirationMs(), roles));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Não autenticado"));
        }
        Usuario usuario = usuarioService.buscarPorId(authenticatedUser.id());
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuário não encontrado"));
        }
        return ResponseEntity.ok(Map.of(
                "id", usuario.getId(),
                "nome", usuario.getNome(),
                "email", usuario.getEmail(),
                "roles", authenticatedUser.roles(),
                "isProfessor", authenticatedUser.isProfessor(),
                "isAdmin", authenticatedUser.isAdmin()));
    }
}
