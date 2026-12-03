package com.plataforma_academica.plataforma.controller;

import com.plataforma_academica.plataforma.model.Artigo;
import com.plataforma_academica.plataforma.model.Comunidade;
import com.plataforma_academica.plataforma.model.Postagem;
import com.plataforma_academica.plataforma.model.SaladeAula;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.ArtigoRepository;
import com.plataforma_academica.plataforma.repository.ComunidadeRepository;
import com.plataforma_academica.plataforma.repository.PostagemRepository;
import com.plataforma_academica.plataforma.repository.SaladeAulaRepository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = { "USER", "PROFESSOR", "ADMIN" })
@Transactional
class PaginationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PostagemRepository postagemRepository;

    @Autowired
    private SaladeAulaRepository salaRepository;

    @Autowired
    private ArtigoRepository artigoRepository;

    @Autowired
    private ComunidadeRepository comunidadeRepository;

    private Usuario criarUsuario(String nome, String email) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha("$2a$10$abcdefghijklmnopqrstuv");
        return usuarioRepository.save(u);
    }

    @Test
    void postagensPaginado_DeveRetornarPaginaCorretaETotais() throws Exception {
        Usuario autor = criarUsuario("Autor Pag", "autor.pag@escola.edu");
        for (int i = 1; i <= 5; i++) {
            Postagem p = new Postagem();
            p.setTitulo("Post " + i);
            p.setConteudo("Conteúdo " + i);
            p.setAutor(autor);
            postagemRepository.save(p);
        }

        mockMvc.perform(get("/api/postagens/paginado").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(5)))
                .andExpect(jsonPath("$.totalPages", is(3)))
                .andExpect(jsonPath("$.number", is(0)));

        mockMvc.perform(get("/api/postagens/paginado").param("page", "2").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.last", is(true)));
    }

    @Test
    void salasUsuariosArtigosComunidadesPaginado_DeveRetornarPageValidoELimitarMaxSize() throws Exception {
        Usuario autor = criarUsuario("Autor Geral", "autor.geral@escola.edu");
        criarUsuario("Outro Usuario", "outro.geral@escola.edu");

        for (int i = 1; i <= 3; i++) {
            SaladeAula sala = new SaladeAula();
            sala.setNome("Sala " + i);
            sala.setCriador(autor);
            sala.setCodigoSala("PAG0000" + i);
            salaRepository.save(sala);

            Artigo artigo = new Artigo();
            artigo.setTitulo("Artigo " + i);
            artigo.setConteudo("Texto " + i);
            artigo.setAutor(autor);
            artigoRepository.save(artigo);

            Comunidade com = new Comunidade();
            com.setNome("Comunidade " + i);
            com.setDescricao("Desc " + i);
            com.setDono(autor);
            comunidadeRepository.save(com);
        }

        mockMvc.perform(get("/api/saladeaula/paginado").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(3)));

        mockMvc.perform(get("/api/usuarios/paginado").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(2)));

        mockMvc.perform(get("/api/artigos/paginado").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(3)));

        // Solicitar size=500 deve ser limitado pelo max-page-size=100
        mockMvc.perform(get("/api/comunidades/paginado").param("page", "0").param("size", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.size", lessThanOrEqualTo(100)));
    }
}
