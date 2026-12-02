package com.plataforma_academica.plataforma.security;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void endpointPrivado_DeveRetornar401_SemToken() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endpointPublicoHealth_DeveRetornar200_SemToken() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    void endpointPrivado_DeveRetornar200_ComJwtValido() throws Exception {
        String token = jwtService.generateToken(
                UUID.randomUUID(),
                "aluno@escola.edu",
                List.of("ROLE_USER"));

        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void endpointPrivado_DeveRetornar401_ComJwtAdulterado() throws Exception {
        String token = jwtService.generateToken(
                UUID.randomUUID(),
                "aluno@escola.edu",
                List.of("ROLE_USER"));

        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", "Bearer " + token + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endpointAdminHealth_DeveRetornar403_ParaUsuarioComum() throws Exception {
        String userToken = jwtService.generateToken(
                UUID.randomUUID(),
                "aluno@escola.edu",
                List.of("ROLE_USER"));

        mockMvc.perform(get("/api/health/memory")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void endpointAdminHealth_DeveRetornar200_ParaAdmin() throws Exception {
        String adminToken = jwtService.generateToken(
                UUID.randomUUID(),
                "admin@escola.edu",
                List.of("ROLE_ADMIN"));

        mockMvc.perform(get("/api/health/memory")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
