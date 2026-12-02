package com.plataforma_academica.plataforma.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.plataforma_academica.plataforma.dto.SubmissaoAtividadeDTO;
import com.plataforma_academica.plataforma.dto.SubmissaoAtividadeResponseDTO;
import com.plataforma_academica.plataforma.mapper.SubmissaoAtividadeMapper;
import com.plataforma_academica.plataforma.model.SubmissaoAtividade;
import com.plataforma_academica.plataforma.service.SubmissaoAtividadeService;

/**
 * Controller REST para submissões e avaliações de atividades acadêmicas.
 */
@RestController
@RequestMapping("/api/submissaoatividade")
public class SubmissaoAtividadeController {

    private final SubmissaoAtividadeService submissaoService;

    public SubmissaoAtividadeController(SubmissaoAtividadeService submissaoService) {
        this.submissaoService = submissaoService;
    }

    @PostMapping(value = "/atividade/{atividadeId}/aluno/{alunoId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SubmissaoAtividadeResponseDTO> enviarSubmissaoJson(
            @PathVariable UUID atividadeId,
            @PathVariable UUID alunoId,
            @RequestBody SubmissaoAtividadeDTO dto) {
        SubmissaoAtividade salva = submissaoService.enviarSubmissao(atividadeId, alunoId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(SubmissaoAtividadeMapper.toResponse(salva));
    }

    @PostMapping(value = "/atividade/{atividadeId}/aluno/{alunoId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissaoAtividadeResponseDTO> enviarSubmissaoComArquivo(
            @PathVariable UUID atividadeId,
            @PathVariable UUID alunoId,
            @RequestParam(value = "descricao", required = false) String descricao,
            @RequestParam(value = "arquivo", required = false) MultipartFile arquivo) {
        SubmissaoAtividade salva = submissaoService.enviarSubmissaoComArquivo(atividadeId, alunoId, descricao, arquivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(SubmissaoAtividadeMapper.toResponse(salva));
    }

    @GetMapping("/atividade/{atividadeId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    public ResponseEntity<List<SubmissaoAtividadeResponseDTO>> listarPorAtividade(@PathVariable UUID atividadeId) {
        List<SubmissaoAtividadeResponseDTO> lista = submissaoService.listarSubmissoesPorAtividade(atividadeId)
                .stream()
                .map(SubmissaoAtividadeMapper::toResponse)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/atividade/{atividadeId}/aluno/{alunoId}")
    public ResponseEntity<SubmissaoAtividadeResponseDTO> buscarSubmissaoDoAluno(
            @PathVariable UUID atividadeId,
            @PathVariable UUID alunoId) {
        SubmissaoAtividade submissao = submissaoService.buscarSubmissaoDoAluno(atividadeId, alunoId);
        return ResponseEntity.ok(SubmissaoAtividadeMapper.toResponse(submissao));
    }

    @GetMapping("/aluno/{alunoId}/sala/{salaId}")
    public ResponseEntity<List<SubmissaoAtividadeResponseDTO>> listarPorAlunoESala(
            @PathVariable UUID alunoId,
            @PathVariable UUID salaId) {
        List<SubmissaoAtividadeResponseDTO> lista = submissaoService.listarSubmissoesPorAlunoESala(alunoId, salaId)
                .stream()
                .map(SubmissaoAtividadeMapper::toResponse)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/corrigir/{submissaoId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    public ResponseEntity<SubmissaoAtividadeResponseDTO> corrigirSubmissao(
            @PathVariable UUID submissaoId,
            @RequestParam Double nota,
            @RequestParam(required = false) String feedback) {
        SubmissaoAtividade corrigida = submissaoService.corrigirSubmissao(submissaoId, nota, feedback);
        return ResponseEntity.ok(SubmissaoAtividadeMapper.toResponse(corrigida));
    }

    @PutMapping({ "/{submissaoId}/recebida", "/marcar-recebida/{submissaoId}" })
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    public ResponseEntity<SubmissaoAtividadeResponseDTO> marcarComoRecebida(@PathVariable UUID submissaoId) {
        SubmissaoAtividade atualizada = submissaoService.marcarComoRecebida(submissaoId);
        return ResponseEntity.ok(SubmissaoAtividadeMapper.toResponse(atualizada));
    }
}
