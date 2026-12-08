package com.plataforma_academica.plataforma.controller;

import java.util.UUID;

import com.plataforma_academica.plataforma.dto.AtividadeDTO;
import com.plataforma_academica.plataforma.dto.AtividadeResponseDTO;
import com.plataforma_academica.plataforma.dto.SalaDeAulaDTO;
import com.plataforma_academica.plataforma.dto.SalaDeAulaResponseDTO;
import com.plataforma_academica.plataforma.mapper.AtividadeMapper;
import com.plataforma_academica.plataforma.mapper.SalaDeAulaMapper;
import com.plataforma_academica.plataforma.model.Atividade;
import com.plataforma_academica.plataforma.model.SaladeAula;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.security.CurrentUserSecurity;
import com.plataforma_academica.plataforma.service.SaladeAulaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * ============================================================================
 *  SALA DE AULA CONTROLLER — Plataforma Acadêmica
 * ============================================================================
 *
 * Este controlador é responsável por toda a orquestração da funcionalidade de
 * "Sala de Aula" dentro da plataforma acadêmica. Ele expõe endpoints REST que
 * permitem:
 *
 * ---------------------------------------------------------------------------
 *  ✔ Criar salas de aula
 *  ✔ Listar salas
 *  ✔ Buscar sala por ID
 *  ✔ Excluir salas
 *
 *  ✔ Adicionar membros à sala
 *  ✔ Remover membros
 *  ✔ Listar membros
 *
 *  ✔ Criar atividades dentro da sala
 *  ✔ Atualizar atividades
 *  ✔ Remover atividades
 *  ✔ Listar atividades da sala
 *  ✔ Buscar atividade por ID
 * ---------------------------------------------------------------------------
 *
 * REGRAS DE NEGÓCIO IMPORTANTES:
 * - Somente o CRIADOR da sala pode:
 *      • adicionar membros
 *      • remover membros
 *      • criar atividades
 *      • atualizar atividades
 *      • deletar atividades
 *      • deletar a sala
 *
 * - Membros comuns podem:
 *      • visualizar sala
 *      • visualizar membros
 *      • visualizar atividades
 *
 * O controller permanece fino: toda a lógica de validação, regras de permissão,
 * e processamento dos dados é delegada ao SaladeAulaService.
 * ============================================================================
 */
/**
 * Controller REST responsável pela gestão de Salas de Aula.
 * 
 * Camada: Presentation / REST Controller (Academic Context)
 * Contexto de Negócio: Criação, membros, atividades e conteúdo dentro de
 * turmas.
 * Padrões aplicados: RestController, CrossOrigin, DTOs, MultipartFile.
 * 
 * @see SaladeAulaService
 * @see docs/domain/academic_context.md
 * @see REQ-018 (Criação de Salas de Aula)
 */
@RestController
@RequestMapping("/api/saladeaula")
@CrossOrigin(origins = "http://localhost:4200")
public class SaladeAulaController {

    private static final Logger log = LoggerFactory.getLogger(SaladeAulaController.class);

    private final SaladeAulaService salaService;

    public SaladeAulaController(SaladeAulaService salaService) {
        this.salaService = salaService;
    }

    // =========================================================================
    // CRUD DA SALA DE AULA
    // =========================================================================

    /**
     * Cria uma nova sala de aula.
     *
     * O usuário criador deve ser enviado via path variable.
     * Apenas usuários válidos podem criar salas.
     *
     * @param salaDTO   objeto com nome, descrição, etc.
     * @param criadorId ID do usuário criador
     */
    @PostMapping("/criar/{criadorId}")
    public ResponseEntity<SalaDeAulaResponseDTO> criarSala(@Valid @RequestBody SalaDeAulaDTO salaDTO,
            @PathVariable UUID criadorId) {
        CurrentUserSecurity.requireOwnerOrAdmin(criadorId,
                "Você não tem permissão para criar salas em nome de outro usuário.");
        SaladeAula sala = new SaladeAula();
        sala.setNome(salaDTO.getNome());
        SaladeAula salaCriada = salaService.criarSala(sala, criadorId);
        return ResponseEntity.ok(SalaDeAulaMapper.toResponse(salaCriada));
    }

    /**
     * Lista todas as salas existentes.
     */
    @GetMapping
    public ResponseEntity<List<SalaDeAulaResponseDTO>> listarSalas() {
        List<SaladeAula> salas = salaService.listarTodasSalas();
        return ResponseEntity.ok(salas.stream().map(SalaDeAulaMapper::toResponse).toList());
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<SalaDeAulaResponseDTO>> listarSalasPaginado(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(salaService.listarTodasSalas(pageable).map(SalaDeAulaMapper::toResponse));
    }

    /**
     * Busca uma sala pelo seu ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SalaDeAulaResponseDTO> buscarPorId(@PathVariable UUID id) {
        log.debug("[GET /api/saladeaula/{}] Buscando sala", id);
        SaladeAula sala = salaService.buscarSalaPorId(id);
        log.debug("[GET /api/saladeaula/{}] Retornando: {}", id, sala.getNome());
        return ResponseEntity.ok(SalaDeAulaMapper.toResponse(sala));
    }

    /**
     * Deleta uma sala.
     *
     * Somente o criador pode realizar essa ação.
     *
     * @param id     ID da sala
     * @param userId ID do possível criador
     */
    @DeleteMapping("/{id}/usuario/{userId}")
    public ResponseEntity<Void> deletarSala(@PathVariable UUID id,
            @PathVariable UUID userId) {
        salaService.deletarSala(id, userId);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // GERENCIAMENTO DE MEMBROS
    // =========================================================================

    /**
     * Adiciona um membro à sala.
     *
     * Somente o criador da sala pode adicionar novos membros.
     *
     * @param salaId    ID da sala
     * @param membroId  ID do usuário a ser adicionado
     * @param creatorId ID do criador da sala
     */
    @PostMapping("/{salaId}/add-membro/{membroId}/criador/{creatorId}")
    public ResponseEntity<SalaDeAulaResponseDTO> adicionarMembro(
            @PathVariable UUID salaId,
            @PathVariable UUID membroId,
            @PathVariable UUID creatorId) {
        salaService.adicionarMembro(salaId, membroId, creatorId);
        SaladeAula sala = salaService.buscarSalaPorId(salaId);
        return ResponseEntity.ok(SalaDeAulaMapper.toResponse(sala));
    }

    /**
     * Lista todos os membros de uma sala.
     */
    @GetMapping("/{salaId}/membros")
    public ResponseEntity<List<Usuario>> listarMembros(@PathVariable UUID salaId) {
        return ResponseEntity.ok(salaService.listarMembros(salaId));
    }

    /**
     * Remove um membro.
     *
     * Regras:
     * - O criador deve autorizar
     * - O membro deve estar na sala
     */
    @DeleteMapping("/{salaId}/remover-membro/{membroId}/criador/{creatorId}")
    public ResponseEntity<Void> removerMembro(
            @PathVariable UUID salaId,
            @PathVariable UUID membroId,
            @PathVariable UUID creatorId) {
        salaService.removerMembro(salaId, membroId, creatorId);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // GERENCIAMENTO DE ATIVIDADES
    // =========================================================================

    /**
     * Cria uma nova atividade na sala.
     *
     * Apenas o criador pode adicionar atividades.
     *
     * @param salaId       ID da sala
     * @param creatorId    ID do criador
     * @param atividadeDTO objeto com título, descrição, etc.
     */
    @PostMapping(value = "/{salaId}/atividade/criar/{creatorId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AtividadeResponseDTO> criarAtividade(
            @PathVariable UUID salaId,
            @PathVariable UUID creatorId,
            @Valid @RequestBody AtividadeDTO atividadeDTO) {
        CurrentUserSecurity.requireOwnerOrAdmin(creatorId,
                "Você não tem permissão para criar atividades em nome de outro usuário.");
        Atividade atividade = salaService.cadastrarAtividade(salaId, atividadeDTO, creatorId);
        return ResponseEntity.ok(AtividadeMapper.toResponse(atividade));
    }

    @PostMapping(value = "/{salaId}/atividade/criar/{creatorId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AtividadeResponseDTO> criarAtividadeComDocumento(
            @PathVariable UUID salaId,
            @PathVariable UUID creatorId,
            @RequestParam String titulo,
            @RequestParam String descricao,
            @RequestParam(required = false) String tipoDocumentoSubmissao,
            @RequestParam String dataEntrega,
            @RequestParam(required = false) Double pontos,
            @RequestPart(required = false) MultipartFile documento) {
        log.debug("[POST /api/saladeaula/{}/atividade/criar] Com documento: {}", salaId,
                documento != null ? documento.getOriginalFilename() : "sem arquivo");
        AtividadeDTO dto = new AtividadeDTO();
        dto.setTitulo(titulo);
        dto.setDescricao(descricao);
        dto.setTipoDocumentoSubmissao(tipoDocumentoSubmissao);
        dto.setDataEntrega(dataEntrega);
        dto.setPontos(pontos);

        Atividade atividade = salaService.cadastrarAtividadeComDocumento(salaId, dto, creatorId, documento);
        log.debug("[POST /api/saladeaula/{}/atividade/criar] Sucesso: ID={}, Doc={}", salaId, atividade.getId(),
                atividade.getDocumentoUrl());
        return ResponseEntity.ok(AtividadeMapper.toResponse(atividade));
    }

    /**
     * Lista todas as atividades da sala.
     */
    @GetMapping("/{salaId}/atividades")
    public ResponseEntity<List<AtividadeResponseDTO>> listarAtividades(@PathVariable UUID salaId) {
        List<Atividade> atividades = salaService.listarAtividadesPorSala(salaId);
        return ResponseEntity.ok(atividades.stream().map(AtividadeMapper::toResponse).toList());
    }

    /**
     * Busca atividade por ID.
     */
    @GetMapping("/atividade/{atividadeId}")
    public ResponseEntity<AtividadeResponseDTO> buscarAtividade(@PathVariable UUID atividadeId) {
        Atividade atividade = salaService.buscarAtividadePorId(atividadeId);
        return ResponseEntity.ok(AtividadeMapper.toResponse(atividade));
    }

    /**
     * Atualiza uma atividade.
     *
     * Somente o criador da sala pode realizar esta ação.
     */
    @PutMapping("/{salaId}/atividade/atualizar/{creatorId}")
    public ResponseEntity<AtividadeResponseDTO> atualizarAtividade(
            @PathVariable UUID salaId,
            @PathVariable UUID creatorId,
            @Valid @RequestBody AtividadeDTO atividadeDTO) {
        CurrentUserSecurity.requireOwnerOrAdmin(creatorId,
                "Você não tem permissão para editar atividades em nome de outro usuário.");
        Atividade atividade = salaService.atualizarAtividade(salaId, atividadeDTO, creatorId);
        return ResponseEntity.ok(AtividadeMapper.toResponse(atividade));
    }

    /**
     * Deleta uma atividade.
     *
     * Apenas o criador da sala pode remover atividades.
     */
    @DeleteMapping("/atividade/{atividadeId}/criador/{creatorId}")
    public ResponseEntity<Void> deletarAtividade(
            @PathVariable UUID atividadeId,
            @PathVariable UUID creatorId) {
        salaService.deletarAtividade(atividadeId, creatorId);
        return ResponseEntity.noContent().build();
    }
}