package com.plataforma_academica.plataforma.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.plataforma_academica.plataforma.dto.SubmissaoAtividadeDTO;
import com.plataforma_academica.plataforma.mapper.SubmissaoAtividadeMapper;
import com.plataforma_academica.plataforma.model.Atividade;
import com.plataforma_academica.plataforma.model.SaladeAula;
import com.plataforma_academica.plataforma.model.SubmissaoAtividade;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.AtividadeRepository;
import com.plataforma_academica.plataforma.repository.SubmissaoAtividadeRespository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;
import com.plataforma_academica.plataforma.security.CurrentUserSecurity;

import jakarta.persistence.EntityNotFoundException;

/**
 * Implementação segura do serviço de Submissões de Atividades.
 * Valida pertencimento à sala e duplicidade antes de persistir arquivos,
 * impede mass assignment de nota/feedback e valida limites na correção.
 */
@Service
public class SubmissaoAtividadeServiceImpl implements SubmissaoAtividadeService {

    private final SubmissaoAtividadeRespository submissaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacaoService notificacaoService;
    private FileStorageService fileStorageService = new FileStorageService();

    public SubmissaoAtividadeServiceImpl(
            SubmissaoAtividadeRespository submissaoRepository,
            AtividadeRepository atividadeRepository,
            UsuarioRepository usuarioRepository,
            NotificacaoService notificacaoService) {
        this.submissaoRepository = submissaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacaoService = notificacaoService;
    }

    @Autowired(required = false)
    public void setFileStorageService(FileStorageService fileStorageService) {
        if (fileStorageService != null) {
            this.fileStorageService = fileStorageService;
        }
    }

    @Override
    @Transactional
    public SubmissaoAtividade enviarSubmissao(UUID atividadeId, UUID alunoId, SubmissaoAtividade submissao) {
        CurrentUserSecurity.requireOwnerOrAdmin(alunoId,
                "Você só pode enviar submissões em seu próprio nome.");
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new EntityNotFoundException("Atividade não encontrada."));

        Usuario aluno = usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado."));

        validarElegibilidadeSubmissao(atividade, alunoId);

        // Previne mass assignment de campos controlados pelo professor/sistema
        submissao.setId(null);
        submissao.setNota(null);
        submissao.setFeedback(null);
        submissao.setDataCorrecao(null);
        submissao.setRecebida(false);
        submissao.setDataRecebimento(null);

        submissao.setAluno(aluno);
        submissao.setAtividade(atividade);
        submissao.setDataSubmissao(LocalDateTime.now());

        SubmissaoAtividade savedSubmissao = submissaoRepository.save(submissao);

        if (atividade.getAutor() != null && atividade.getAutor().getId() != null) {
            String mensagem = "Nova submissão recebida de " + aluno.getNome() + " na atividade '"
                    + atividade.getTitulo() + "'";
            notificacaoService.criarNotificacao(atividade.getAutor().getId(), mensagem, "SUBMISSAO",
                    savedSubmissao.getId());
        }

        return savedSubmissao;
    }

    @Override
    @Transactional
    public SubmissaoAtividade enviarSubmissao(UUID atividadeId, UUID alunoId, SubmissaoAtividadeDTO dto) {
        SubmissaoAtividade submissao = SubmissaoAtividadeMapper.toEntity(dto, null, null);
        if (submissao == null) {
            throw new IllegalArgumentException("Dados da submissão são obrigatórios.");
        }
        return enviarSubmissao(atividadeId, alunoId, submissao);
    }

    @Override
    @Transactional
    public SubmissaoAtividade enviarSubmissaoComArquivo(UUID atividadeId, UUID alunoId, String descricao,
            MultipartFile arquivo) {
        CurrentUserSecurity.requireOwnerOrAdmin(alunoId,
                "Você só pode enviar submissões em seu próprio nome.");
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new EntityNotFoundException("Atividade não encontrada."));

        usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado."));

        // Valida pertencimento e duplicidade ANTES de gravar arquivo no disco
        validarElegibilidadeSubmissao(atividade, alunoId);

        SubmissaoAtividade submissao = new SubmissaoAtividade();
        submissao.setDescricao(descricao);

        if (arquivo != null && !arquivo.isEmpty()) {
            String urlDocumento = fileStorageService.storeDocument(arquivo);
            submissao.setUrlDocumento(urlDocumento);
        }

        return enviarSubmissao(atividadeId, alunoId, submissao);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissaoAtividade> listarSubmissoesPorAtividade(UUID atividadeId) {
        atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new EntityNotFoundException("Atividade não encontrada."));

        return submissaoRepository.findByAtividadeId(atividadeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissaoAtividade> listarSubmissoesPorAluno(UUID alunoId) {
        CurrentUserSecurity.requireOwnerOrProfessorOrAdmin(alunoId,
                "Acesso negado às submissões de outro aluno.");
        usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado."));

        return submissaoRepository.findByAlunoId(alunoId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissaoAtividade> listarSubmissoesPorAlunoESala(UUID alunoId, UUID salaId) {
        CurrentUserSecurity.requireOwnerOrProfessorOrAdmin(alunoId,
                "Acesso negado às submissões de outro aluno.");
        usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado."));

        return submissaoRepository.findByAlunoIdAndAtividade_SalaDeAula_Id(alunoId, salaId);
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissaoAtividade buscarSubmissaoDoAluno(UUID atividadeId, UUID alunoId) {
        CurrentUserSecurity.requireOwnerOrProfessorOrAdmin(alunoId,
                "Acesso negado à submissão de outro aluno.");
        SubmissaoAtividade submissao = submissaoRepository.findByAtividadeIdAndAlunoId(atividadeId, alunoId);

        if (submissao == null) {
            throw new EntityNotFoundException("Submissão não encontrada para este aluno.");
        }

        return submissao;
    }

    @Override
    @Transactional
    public SubmissaoAtividade corrigirSubmissao(UUID submissaoId, Double nota, String feedback) {
        SubmissaoAtividade submissao = submissaoRepository.findById(submissaoId)
                .orElseThrow(() -> new EntityNotFoundException("Submissão não encontrada."));

        if (nota != null) {
            double maxPontos = (submissao.getAtividade() != null && submissao.getAtividade().getPontos() != null)
                    ? submissao.getAtividade().getPontos()
                    : 10.0;
            if (nota < 0.0 || nota > maxPontos) {
                throw new IllegalArgumentException("Nota deve estar entre 0 e " + maxPontos);
            }
        }

        submissao.setNota(nota);
        submissao.setFeedback(feedback);
        submissao.setDataCorrecao(LocalDateTime.now());

        SubmissaoAtividade saved = submissaoRepository.save(submissao);

        if (submissao.getAluno() != null && submissao.getAluno().getId() != null) {
            String titulo = submissao.getAtividade() != null ? submissao.getAtividade().getTitulo() : "Atividade";
            StringBuilder mensagem = new StringBuilder("Sua atividade '").append(titulo).append("' foi corrigida.");
            if (nota != null) {
                mensagem.append(" Nota: ").append(nota);
            }
            if (feedback != null && !feedback.isEmpty()) {
                mensagem.append(" Feedback: ").append(feedback);
            }
            notificacaoService.criarNotificacao(submissao.getAluno().getId(), mensagem.toString(), "CORRECAO",
                    saved.getId());
        }

        return saved;
    }

    @Override
    @Transactional
    public SubmissaoAtividade marcarComoRecebida(UUID submissaoId) {
        SubmissaoAtividade submissao = submissaoRepository.findById(submissaoId)
                .orElseThrow(() -> new EntityNotFoundException("Submissão não encontrada."));

        submissao.setRecebida(true);
        submissao.setDataRecebimento(LocalDateTime.now());

        return submissaoRepository.save(submissao);
    }

    private void validarElegibilidadeSubmissao(Atividade atividade, UUID alunoId) {
        SaladeAula sala = atividade.getSalaDeAula();
        boolean membro = sala != null && sala.getUsuarios() != null && sala.getUsuarios().stream()
                .anyMatch(u -> u.getId().equals(alunoId));

        if (!membro) {
            throw new SecurityException("Este usuário não pertence à sala dessa atividade.");
        }

        SubmissaoAtividade existente = submissaoRepository
                .findByAtividadeIdAndAlunoId(atividade.getId(), alunoId);

        if (existente != null) {
            throw new IllegalStateException("Este aluno já enviou essa atividade.");
        }
    }
}
