package com.plataforma_academica.plataforma.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plataforma_academica.plataforma.model.Artigo;
import com.plataforma_academica.plataforma.model.Comunidade;
import com.plataforma_academica.plataforma.model.Postagem;
import com.plataforma_academica.plataforma.model.Professor;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.ArtigoRepository;
import com.plataforma_academica.plataforma.repository.ComunidadeRepository;
import com.plataforma_academica.plataforma.repository.PostagemRepository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;

/**
 * Endpoint de seed restrito exclusivamente ao profile {@code dev} via HTTP POST,
 * sempre armazenando senhas criptografadas com BCrypt.
 */
@Profile("dev")
@RestController
@RequestMapping("/api/seed")
public class SeedController {

    private final UsuarioRepository usuarioRepository;
    private final PostagemRepository postagemRepository;
    private final ComunidadeRepository comunidadeRepository;
    private final ArtigoRepository artigoRepository;
    private final PasswordEncoder passwordEncoder;

    public SeedController(
            UsuarioRepository usuarioRepository,
            PostagemRepository postagemRepository,
            ComunidadeRepository comunidadeRepository,
            ArtigoRepository artigoRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.postagemRepository = postagemRepository;
        this.comunidadeRepository = comunidadeRepository;
        this.artigoRepository = artigoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<String> popularDados() {
        if (usuarioRepository.count() > 0) {
            return ResponseEntity.ok("Banco já possui dados cadastrados!");
        }

        String senhaHash = passwordEncoder.encode("senha123");

        Usuario ana = new Usuario();
        ana.setNome("Ana Clara");
        ana.setSobrenome("Silva");
        ana.setEmail("ana@academica.edu");
        ana.setSenha(senhaHash);
        ana.setSenhaHash(senhaHash);
        ana.setEmailConfirmado(true);
        ana.setDescricao("Estudante de Engenharia");
        ana.setInstituicaoEnsino("UFRJ");
        ana.setCidade("Rio de Janeiro");
        ana.setPais("Brasil");
        usuarioRepository.save(ana);

        Usuario bruno = new Usuario();
        bruno.setNome("Bruno Lima");
        bruno.setSobrenome("Lima");
        bruno.setEmail("bruno@academica.edu");
        bruno.setSenha(senhaHash);
        bruno.setSenhaHash(senhaHash);
        bruno.setEmailConfirmado(true);
        bruno.setDescricao("Pesquisador");
        bruno.setInstituicaoEnsino("USP");
        bruno.setCidade("São Paulo");
        bruno.setPais("Brasil");
        usuarioRepository.save(bruno);

        Professor carlos = new Professor();
        carlos.setNome("Carlos Mendes");
        carlos.setSobrenome("Mendes");
        carlos.setEmail("carlos@academica.edu");
        carlos.setSenha(senhaHash);
        carlos.setSenhaHash(senhaHash);
        carlos.setEmailConfirmado(true);
        carlos.setDescricao("Professor de Matemática");
        carlos.setInstituicaoEnsino("UNICAMP");
        carlos.setCidade("Campinas");
        carlos.setPais("Brasil");
        carlos.setMatricula("PROF-001");
        usuarioRepository.save(carlos);

        Postagem p1 = new Postagem();
        p1.setTitulo("Bem-vindo à plataforma!");
        p1.setConteudo("Este é um exemplo de postagem ilustrativa para o feed acadêmico.");
        p1.setAutor(ana);
        postagemRepository.save(p1);

        Comunidade com = new Comunidade();
        com.setNome("Comunidade de Matemática");
        com.setDescricao("Espaço para discutir problemas de cálculo e álgebra.");
        comunidadeRepository.save(com);

        Artigo art = new Artigo();
        art.setTitulo("Introdução ao Cálculo Vetorial");
        art.setConteudo("Artigo ilustrativo sobre vetores e aplicações.");
        art.setAutor(carlos);
        artigoRepository.save(art);

        return ResponseEntity.ok("Dados ilustrativos inseridos com sucesso!");
    }
}
