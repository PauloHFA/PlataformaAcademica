package com.plataforma_academica.plataforma.service;

import java.util.UUID;

import com.plataforma_academica.plataforma.model.Notificacao;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.NotificacaoRepository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;
import com.plataforma_academica.plataforma.security.CurrentUserSecurity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Implementação do serviço de notificações.
 * 
 * Camada: Application Service
 * Responsabilidades: Criar, listar e gerenciar notificações para usuários,
 * vinculando mensagens a eventos de referência no sistema.
 */
/**
 * Implementação do serviço de Notificações.
 * 
 * Camada: Application / Business Service (Identity Context)
 * Padrões aplicados: Service Layer, Repository Pattern.
 * 
 * @see NotificacaoService
 * @see REQ-005 (Sistema de Notificações)
 */
@Service
public class NotificacaoServiceImpl implements NotificacaoService {

    @Autowired
    private NotificacaoRepository notificacaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private NotificationService notificationService;

    @Override
    public void criarNotificacao(UUID usuarioId, String mensagem, String tipo, UUID referenciaId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(usuario);
        notificacao.setMensagem(mensagem);
        notificacao.setTipo(tipo);
        notificacao.setReferenciaId(referenciaId);
        notificacaoRepository.save(notificacao);

        // Enviar via WebSocket
        notificationService.notificarUsuario(usuarioId, mensagem);
    }

    @Override
    public List<Notificacao> listarNotificacoes(UUID usuarioId) {
        CurrentUserSecurity.requireOwnerOrAdmin(usuarioId,
                "Acesso negado às notificações de outro usuário.");
        return notificacaoRepository.findByUsuarioIdOrderByDataCriacaoDesc(usuarioId);
    }

    @Override
    public void marcarComoLida(UUID notificacaoId) {
        Notificacao notificacao = notificacaoRepository.findById(notificacaoId).orElseThrow();
        UUID ownerId = notificacao.getUsuario() != null ? notificacao.getUsuario().getId() : null;
        CurrentUserSecurity.requireOwnerOrAdmin(ownerId,
                "Você não tem permissão para alterar notificações de outro usuário.");
        notificacao.setLida(true);
        notificacaoRepository.save(notificacao);
    }

    @Override
    public Long contarNaoLidas(UUID usuarioId) {
        CurrentUserSecurity.requireOwnerOrAdmin(usuarioId,
                "Acesso negado às notificações de outro usuário.");
        return notificacaoRepository.countByUsuarioIdAndLida(usuarioId, false);
    }
}
