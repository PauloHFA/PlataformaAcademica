package com.plataforma_academica.plataforma.security;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.plataforma_academica.plataforma.model.Postagem;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.PostagemRepository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class IdorAndValidationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PostagemRepository postagemRepository;

    private Usuario criarUsuario(String nome, String email) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha("$2a$10$abcdefghijklmnopqrstuv");
        return usuarioRepository.save(u);
    }

    @Test
    void idorMensagens_DeveRetornar403_QuandoUsuarioTentaEnviarOuLerConversasDeOutro() throws Exception {
        Usuario alice = criarUsuario("Alice", "alice.idor@escola.edu");
        Usuario bob = criarUsuario("Bob", "bob.idor@escola.edu");

        String tokenAlice = jwtService.generateToken(alice.getId(), alice.getEmail(), List.of("ROLE_ALUNO"));

        // Alice tenta enviar mensagem se passando por Bob
        Map<String, Object> payload = Map.of(
                "remetenteId", bob.getId().toString(),
                "destinatarioId", alice.getId().toString(),
                "conteudo", "Mensagem falsificada");

        mockMvc.perform(post("/api/mensagens/enviar")
                        .header("Authorization", "Bearer " + tokenAlice)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isForbidden());

        // Alice tenta listar conversas privadas de Bob
        mockMvc.perform(get("/api/mensagens/conversas/{usuarioId}", bob.getId())
                        .header("Authorization", "Bearer " + tokenAlice))
                .andExpect(status().isForbidden());

        // Alice lista suas próprias conversas -> 200 OK
        mockMvc.perform(get("/api/mensagens/conversas/{usuarioId}", alice.getId())
                        .header("Authorization", "Bearer " + tokenAlice))
                .andExpect(status().isOk());
    }

    @Test
    void idorPostagens_DeveBloquearExclusaoPorTerceiroEPermitirAutorOuAdmin() throws Exception {
        Usuario alice = criarUsuario("Alice Post", "alice.post@escola.edu");
        Usuario bob = criarUsuario("Bob Post", "bob.post@escola.edu");

        Postagem postBob = new Postagem();
        postBob.setTitulo("Post do Bob");
        postBob.setConteudo("Conteúdo original");
        postBob.setAutor(bob);
        Postagem salvo = postagemRepository.save(postBob);

        String tokenAlice = jwtService.generateToken(alice.getId(), alice.getEmail(), List.of("ROLE_ALUNO"));
        String tokenBob = jwtService.generateToken(bob.getId(), bob.getEmail(), List.of("ROLE_ALUNO"));

        // Alice não pode deletar post do Bob
        mockMvc.perform(delete("/api/postagens/{id}", salvo.getId())
                        .header("Authorization", "Bearer " + tokenAlice))
                .andExpect(status().isForbidden());

        // Bob pode deletar seu próprio post
        mockMvc.perform(delete("/api/postagens/{id}", salvo.getId())
                        .header("Authorization", "Bearer " + tokenBob))
                .andExpect(status().isNoContent());
    }

    @Test
    void idorPerfilEAmizades_DeveRetornar403_QuandoAlteraOuAgeEmNomeDeOutroUsuario() throws Exception {
        Usuario alice = criarUsuario("Alice Perfil", "alice.perfil@escola.edu");
        Usuario bob = criarUsuario("Bob Perfil", "bob.perfil@escola.edu");

        String tokenAlice = jwtService.generateToken(alice.getId(), alice.getEmail(), List.of("ROLE_ALUNO"));

        // Alice tenta atualizar o perfil do Bob
        mockMvc.perform(put("/api/perfis/{id}", bob.getId())
                        .header("Authorization", "Bearer " + tokenAlice)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":\"Hackeado\"}"))
                .andExpect(status().isForbidden());

        // Alice tenta enviar solicitação de amizade em nome do Bob
        Map<String, Object> amizadePayload = Map.of(
                "solicitanteId", bob.getId().toString(),
                "destinatarioId", alice.getId().toString());

        mockMvc.perform(post("/api/amizades")
                        .header("Authorization", "Bearer " + tokenAlice)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(amizadePayload)))
                .andExpect(status().isForbidden());
    }

    @Test
    void beanValidation_DeveRetornar400ComErrosDeCampo_QuandoDtoInvalido() throws Exception {
        UUID userId = UUID.randomUUID();
        String tokenProf = jwtService.generateToken(userId, "prof.val@escola.edu", List.of("ROLE_PROFESSOR"));

        // Sala com nome em branco
        mockMvc.perform(post("/api/saladeaula/criar/{criadorId}", userId)
                        .header("Authorization", "Bearer " + tokenProf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nome").exists());

        // Postagem com título em branco
        mockMvc.perform(post("/api/postagens")
                        .header("Authorization", "Bearer " + tokenProf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"   \",\"conteudo\":\"ok\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.titulo").exists());

        // Mensagem com conteúdo em branco
        Map<String, Object> msgInvalida = Map.of(
                "remetenteId", userId.toString(),
                "destinatarioId", UUID.randomUUID().toString(),
                "conteudo", "   ");

        mockMvc.perform(post("/api/mensagens/enviar")
                        .header("Authorization", "Bearer " + tokenProf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(msgInvalida)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.conteudo").exists());
    }
}
