package com.plataforma_academica.plataforma.security;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.plataforma_academica.plataforma.model.Professor;
import com.plataforma_academica.plataforma.model.Usuario;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("chave-secreta-de-teste-com-mais-de-32-caracteres-123456", 3600000L,
                new ObjectMapper());
    }

    @Test
    void deveGerarEValidarTokenParaUsuarioComRoles() {
        Professor professor = new Professor();
        professor.setId(UUID.randomUUID());
        professor.setEmail("prof@academica.edu");
        professor.setNome("Carlos");

        String token = jwtService.generateToken(professor);
        Optional<AuthenticatedUser> parsed = jwtService.parseAndValidate(token);

        assertTrue(parsed.isPresent());
        assertEquals(professor.getId(), parsed.get().id());
        assertEquals("prof@academica.edu", parsed.get().email());
        assertTrue(parsed.get().isProfessor());
        assertFalse(parsed.get().isAdmin());
    }

    @Test
    void deveRejeitarTokenAdulterado() {
        Usuario usuario = new Usuario();
        usuario.setId(UUID.randomUUID());
        usuario.setEmail("aluno@academica.edu");

        String token = jwtService.generateToken(usuario);
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertTrue(jwtService.parseAndValidate(tampered).isEmpty());
    }

    @Test
    void deveRejeitarTokenAssinadoComOutraChave() {
        JwtService outroServico = new JwtService("outra-chave-completamente-diferente-32-bytes-minimo!", 3600000L,
                new ObjectMapper());
        String token = outroServico.generateToken(UUID.randomUUID(), "a@b.com", List.of("ROLE_ALUNO"));

        assertTrue(jwtService.parseAndValidate(token).isEmpty());
    }
}
