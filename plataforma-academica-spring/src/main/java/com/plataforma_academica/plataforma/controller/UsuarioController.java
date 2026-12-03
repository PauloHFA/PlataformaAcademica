package com.plataforma_academica.plataforma.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.security.AuthResponseDTO;
import com.plataforma_academica.plataforma.security.JwtService;
import com.plataforma_academica.plataforma.service.EmailConfirmacaoService;
import com.plataforma_academica.plataforma.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    private final UsuarioService usuarioService;
    private final EmailConfirmacaoService emailConfirmacaoService;
    private final JwtService jwtService;
    private final String frontendUrl;

    @Autowired
    public UsuarioController(
            UsuarioService usuarioService,
            @Autowired(required = false) EmailConfirmacaoService emailConfirmacaoService,
            @Autowired(required = false) JwtService jwtService,
            @Value("${app.frontend-url:http://localhost:4200}") String frontendUrl) {
        this.usuarioService = usuarioService;
        this.emailConfirmacaoService = emailConfirmacaoService;
        this.jwtService = jwtService;
        this.frontendUrl = frontendUrl;
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<Usuario>> listarPaginado(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(usuarioService.listarTodos(pageable));
    }

    @GetMapping("/buscarporid")
    public ResponseEntity<?> buscarPorParam(@RequestParam(required = false) String id) {
        return buscarPorIdInterno(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable String id) {
        return buscarPorIdInterno(id);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario usuario) {
        if (usuario == null || usuario.getEmail() == null || usuario.getSenha() == null) {
            return ResponseEntity.status(401).body("Email ou senha incorretos");
        }
        Optional<Usuario> resultado = usuarioService.login(usuario.getEmail(), usuario.getSenha());
        if (resultado.isPresent()) {
            Usuario autenticado = resultado.get();
            if (jwtService != null) {
                List<String> roles = jwtService.resolveRoles(autenticado);
                String token = jwtService.generateToken(autenticado);
                return ResponseEntity.ok(AuthResponseDTO.from(autenticado, token, jwtService.getExpirationMs(), roles));
            }
            return ResponseEntity.ok(autenticado);
        }
        return ResponseEntity.status(401)
                .body(java.util.Collections.singletonMap("error", "Email ou senha incorretos"));
    }

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(@RequestBody Usuario usuario) {
        try {
            Usuario salvo = usuarioService.cadastrarUsuario(usuario);
            if (emailConfirmacaoService != null) {
                try {
                    emailConfirmacaoService.enviarConfirmacao(salvo);
                } catch (Exception mailEx) {
                    log.warn("Usuário cadastrado, mas não foi possível enviar e-mail de confirmação: {}",
                            mailEx.getMessage());
                }
            }
            return ResponseEntity.ok(salvo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/confirmar-email")
    public ResponseEntity<Void> confirmarEmail(@RequestParam String token) {
        try {
            usuarioService.confirmarEmail(token);
            return ResponseEntity.status(302)
                    .location(URI.create(frontendUrl + "/login?confirmado=true"))
                    .build();
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.status(302)
                    .location(URI.create(frontendUrl + "/login?confirmado=false"))
                    .build();
        }
    }

    private ResponseEntity<?> buscarPorIdInterno(String id) {
        if (id == null || id.isBlank() || "NaN".equalsIgnoreCase(id) || "null".equalsIgnoreCase(id)
                || "undefined".equalsIgnoreCase(id)) {
            return ResponseEntity.badRequest().body("ID inválido");
        }
        try {
            UUID uuid = UUID.fromString(id.trim());
            Usuario usuario = usuarioService.buscarPorId(uuid);
            if (usuario == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(usuario);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("ID inválido: formato UUID esperado");
        }
    }
}
