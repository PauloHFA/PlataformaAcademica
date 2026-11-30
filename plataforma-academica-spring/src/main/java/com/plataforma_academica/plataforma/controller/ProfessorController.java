package com.plataforma_academica.plataforma.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plataforma_academica.plataforma.model.Professor;
import com.plataforma_academica.plataforma.repository.ProfessorRepository;
import com.plataforma_academica.plataforma.security.AuthResponseDTO;
import com.plataforma_academica.plataforma.security.JwtService;

/**
 * Controller REST responsável por autenticação e cadastro de Professores.
 */
@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private static final Logger log = LoggerFactory.getLogger(ProfessorController.class);

    private final ProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public ProfessorController(
            ProfessorRepository professorRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.professorRepository = professorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(@RequestBody Professor professor) {
        if (professor == null || professor.getEmail() == null || professor.getEmail().isBlank()
                || professor.getSenha() == null || professor.getSenha().length() < 6) {
            return ResponseEntity.badRequest().body("Email e senha (mínimo 6 caracteres) são obrigatórios");
        }

        if (professorRepository.findByEmail(professor.getEmail().trim()).isPresent()) {
            return ResponseEntity.badRequest().body("Email já cadastrado");
        }

        professor.setId(null);
        professor.setEmail(professor.getEmail().trim());
        String encoded = passwordEncoder.encode(professor.getSenha());
        professor.setSenha(encoded);
        professor.setSenhaHash(encoded);
        professor.setPontos(0.0);
        professor.setMoedas(0.0);
        professor.setNivel("Bronze");
        professor.setEmailConfirmado(false);

        Professor novoProfessor = professorRepository.save(professor);
        log.info("Novo professor cadastrado: id={}", novoProfessor.getId());
        return ResponseEntity.ok(novoProfessor);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Professor professor) {
        if (professor == null || professor.getEmail() == null || professor.getSenha() == null) {
            return ResponseEntity.status(401).body("Email ou senha incorretos");
        }

        Optional<Professor> professorOpt = professorRepository.findByEmail(professor.getEmail().trim());

        if (professorOpt.isPresent()) {
            Professor prof = professorOpt.get();
            String storedPassword = prof.getSenha() != null ? prof.getSenha() : prof.getSenhaHash();
            if (storedPassword != null && passwordEncoder.matches(professor.getSenha(), storedPassword)) {
                List<String> roles = jwtService.resolveRoles(prof);
                String token = jwtService.generateToken(prof);
                log.info("Login de professor autenticado: id={}", prof.getId());
                return ResponseEntity.ok(AuthResponseDTO.from(prof, token, jwtService.getExpirationMs(), roles));
            }
        }

        return ResponseEntity.status(401).body("Email ou senha incorretos");
    }
}
