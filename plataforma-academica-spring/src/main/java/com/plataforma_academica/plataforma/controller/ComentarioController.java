package com.plataforma_academica.plataforma.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plataforma_academica.plataforma.model.Atividade;
import com.plataforma_academica.plataforma.model.Comentario;
import com.plataforma_academica.plataforma.model.Postagem;
import com.plataforma_academica.plataforma.model.SaladeAula;
import com.plataforma_academica.plataforma.model.TipoDestinoComentario;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.AtividadeRepository;
import com.plataforma_academica.plataforma.repository.PostagemRepository;
import com.plataforma_academica.plataforma.repository.SaladeAulaRepository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;
import com.plataforma_academica.plataforma.service.ComentarioService;

/**
 * Controller REST responsável pelo gerenciamento de Comentários.
 * Mapeia {@code /api/comentario} (padrão da API) e mantém {@code /comentario} por retrocompatibilidade.
 */
@RestController
@RequestMapping({ "/api/comentario", "/comentario" })
public class ComentarioController {

    private static final Logger log = LoggerFactory.getLogger(ComentarioController.class);

    @Autowired
    private ComentarioService comentarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private SaladeAulaRepository salaRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private PostagemRepository postagemRepository;

    @GetMapping
    public ResponseEntity<List<Comentario>> listarTodos() {
        return ResponseEntity.ok(comentarioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Comentario> buscarPorId(@PathVariable UUID id) {
        Comentario comentario = comentarioService.buscarPorId(id);
        if (comentario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(comentario);
    }

    @PostMapping
    public ResponseEntity<Comentario> salvar(@RequestBody Map<String, Object> payload) {
        Comentario comentario = new Comentario();
        Object conteudoObj = payload.get("conteudo");
        if (conteudoObj instanceof String conteudo) {
            comentario.setConteudo(conteudo);
        }

        Object tipoDestinoObj = payload.get("tipoDestino");
        if (tipoDestinoObj instanceof String tipoStr && !tipoStr.isBlank()) {
            comentario.setTipoDestino(TipoDestinoComentario.valueOf(tipoStr.trim().toUpperCase()));
        }

        UUID autorId = extractUuid(payload, "autorId", "autor");
        if (autorId != null) {
            Usuario autor = usuarioRepository.findById(autorId)
                    .orElseThrow(() -> new IllegalArgumentException("Autor não encontrado"));
            comentario.setAutor(autor);
        }

        UUID salaId = extractUuid(payload, "saladeAulaId", "saladeAula");
        if (salaId != null) {
            SaladeAula sala = salaRepository.findById(salaId)
                    .orElseThrow(() -> new IllegalArgumentException("Sala não encontrada"));
            comentario.setSaladeAula(sala);
        }

        UUID atividadeId = extractUuid(payload, "atividadeId", "atividade");
        if (atividadeId != null) {
            Atividade atividade = atividadeRepository.findById(atividadeId)
                    .orElseThrow(() -> new IllegalArgumentException("Atividade não encontrada"));
            comentario.setAtividade(atividade);
        }

        UUID postagemId = extractUuid(payload, "postagemId", "postagem");
        if (postagemId != null) {
            Postagem postagem = postagemRepository.findById(postagemId)
                    .orElseThrow(() -> new IllegalArgumentException("Postagem não encontrada"));
            comentario.setPostagem(postagem);
        }

        Comentario salvo = comentarioService.salvar(comentario);
        log.debug("Comentário criado: id={}", salvo.getId());
        URI location = URI.create("/api/comentario/" + salvo.getId());
        return ResponseEntity.created(location).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Comentario> atualizar(
            @PathVariable UUID id,
            @RequestBody Comentario comentarioAtualizado) {
        Comentario atualizado = comentarioService.atualizar(id, comentarioAtualizado);
        if (atualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        Comentario existente = comentarioService.buscarPorId(id);
        if (existente == null) {
            return ResponseEntity.notFound().build();
        }
        comentarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sala/{salaId}")
    public ResponseEntity<List<Comentario>> listarComentariosSala(@PathVariable UUID salaId) {
        List<Comentario> comentarios = comentarioService.listarComentariosPorSala(salaId);
        List<Comentario> filtrados = comentarios.stream()
                .filter(c -> c.getTipoDestino() == TipoDestinoComentario.SALADEAULA)
                .collect(Collectors.toList());
        return ResponseEntity.ok(filtrados);
    }

    @GetMapping("/sala/{salaId}/atividades-gerais")
    public ResponseEntity<List<Comentario>> listarComentariosAtividadesGerais(@PathVariable UUID salaId) {
        List<Comentario> comentarios = comentarioService.listarComentariosPorSala(salaId);
        List<Comentario> filtrados = comentarios.stream()
                .filter(c -> c.getTipoDestino() == TipoDestinoComentario.ATIVIDADES_GERAIS)
                .collect(Collectors.toList());
        return ResponseEntity.ok(filtrados);
    }

    @GetMapping("/atividade/{atividadeId}")
    public ResponseEntity<List<Comentario>> listarComentariosAtividade(@PathVariable UUID atividadeId) {
        return ResponseEntity.ok(comentarioService.listarComentariosPorAtividade(atividadeId));
    }

    @GetMapping("/postagem/{postagemId}")
    public ResponseEntity<List<Comentario>> listarComentariosPostagem(@PathVariable UUID postagemId) {
        return ResponseEntity.ok(comentarioService.listarComentariosPorPostagem(postagemId));
    }

    @SuppressWarnings("unchecked")
    private UUID extractUuid(Map<String, Object> payload, String flatKey, String nestedKey) {
        Object direct = payload.get(flatKey);
        if (direct != null && !direct.toString().isBlank()) {
            return UUID.fromString(direct.toString().trim());
        }
        Object nested = payload.get(nestedKey);
        if (nested instanceof Map<?, ?> nestedMap) {
            Object id = ((Map<String, Object>) nestedMap).get("id");
            if (id != null && !id.toString().isBlank()) {
                return UUID.fromString(id.toString().trim());
            }
        }
        return null;
    }
}
