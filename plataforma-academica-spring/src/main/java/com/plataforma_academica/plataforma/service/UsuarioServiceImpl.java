package com.plataforma_academica.plataforma.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;

/**
 * Implementação do serviço de usuários com hashing BCrypt obrigatório e
 * prevenção contra mass assignment e escalação de privilégio.
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired(required = false)
    public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
        if (passwordEncoder != null) {
            this.passwordEncoder = passwordEncoder;
        }
    }

    @Override
    @Transactional
    public Usuario loginSocial(String email, String nome) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email é obrigatório para login social");
        }
        String normalizedEmail = email.trim().toLowerCase();
        Optional<Usuario> existente = usuarioRepository.findByEmail(normalizedEmail);
        if (existente.isPresent()) {
            Usuario usuario = existente.get();
            usuario.setEmailConfirmado(true);
            usuario.setTokenConfirmacaoEmail(null);
            usuario.setTokenConfirmacaoExpiraEm(null);
            return usuarioRepository.save(usuario);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome == null || nome.isBlank() ? normalizedEmail.split("@")[0] : nome.trim());
        usuario.setEmail(normalizedEmail);
        String encoded = passwordEncoder.encode(UUID.randomUUID().toString());
        usuario.setSenha(encoded);
        usuario.setSenhaHash(encoded);
        usuario.setEmailConfirmado(true);
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario confirmarEmail(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token de confirmação inválido");
        }
        Usuario usuario = usuarioRepository.findByTokenConfirmacaoEmail(token)
                .orElseThrow(() -> new IllegalArgumentException("Token de confirmação inválido"));
        if (usuario.getTokenConfirmacaoExpiraEm() == null
                || usuario.getTokenConfirmacaoExpiraEm().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token de confirmação expirado");
        }
        usuario.setEmailConfirmado(true);
        usuario.setTokenConfirmacaoEmail(null);
        usuario.setTokenConfirmacaoExpiraEm(null);
        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> login(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            return Optional.empty();
        }
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email.trim());

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            String storedPassword = usuario.getSenha() != null ? usuario.getSenha() : usuario.getSenhaHash();
            if (storedPassword != null && isBcryptHash(storedPassword)
                    && passwordEncoder.matches(senha, storedPassword)) {
                return Optional.of(usuario);
            }
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public Usuario cadastrarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email é obrigatório");
        }
        if (usuario.getSenha() == null || usuario.getSenha().length() < 6) {
            throw new IllegalArgumentException("Senha deve ter pelo menos 6 caracteres");
        }

        String normalizedEmail = usuario.getEmail().trim();
        Optional<Usuario> existente = usuarioRepository.findByEmail(normalizedEmail);
        if (existente.isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        // Previne mass assignment em campos privilegiados/gerenciados pelo servidor
        usuario.setId(null);
        usuario.setEmail(normalizedEmail);
        String senhaCriptografada = passwordEncoder.encode(usuario.getSenha());
        usuario.setSenha(senhaCriptografada);
        usuario.setSenhaHash(senhaCriptografada);
        usuario.setPontos(0.0);
        usuario.setMoedas(0.0);
        usuario.setNivel("Bronze");
        usuario.setEmailConfirmado(false);
        usuario.setTokenConfirmacaoEmail(UUID.randomUUID().toString());
        usuario.setTokenConfirmacaoExpiraEm(LocalDateTime.now().plusHours(24));

        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario buscarPorId(UUID id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    @Override
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Usuario> listarTodos(Pageable pageable) {
        return usuarioRepository.findAll(pageable);
    }

    private boolean isBcryptHash(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
