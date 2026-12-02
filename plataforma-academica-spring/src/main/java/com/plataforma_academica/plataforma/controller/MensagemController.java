package com.plataforma_academica.plataforma.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plataforma_academica.plataforma.dto.MensagemDTO;
import com.plataforma_academica.plataforma.model.Mensagem;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.MensagemRepository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;
import com.plataforma_academica.plataforma.security.CurrentUserSecurity;

import jakarta.validation.Valid;

/**
 * Controller REST responsável pelo gerenciamento de Mensagens Diretas e lista de conversas.
 */
@RestController
@RequestMapping("/api/mensagens")
public class MensagemController {

    private final MensagemRepository mensagemRepository;
    private final UsuarioRepository usuarioRepository;

    public MensagemController(MensagemRepository mensagemRepository, UsuarioRepository usuarioRepository) {
        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public record ConversaChatDTO(
            UUID usuarioId,
            String usuarioNome,
            String ultimaMensagem,
            LocalDateTime ultimaAtualizado) {
    }

    @PostMapping("/enviar")
    public ResponseEntity<Mensagem> enviarMensagem(@Valid @RequestBody MensagemDTO dto) {
        CurrentUserSecurity.requireOwnerOrAdmin(dto.getRemetenteId(),
                "Você não tem permissão para enviar mensagens em nome de outro usuário.");
        Mensagem mensagem = new Mensagem(dto.getRemetenteId(), dto.getDestinatarioId(), dto.getConteudo());
        Mensagem salva = mensagemRepository.save(mensagem);
        return ResponseEntity.ok(salva);
    }

    @GetMapping("/conversas/{usuarioId}")
    public ResponseEntity<List<ConversaChatDTO>> obterConversas(@PathVariable UUID usuarioId) {
        CurrentUserSecurity.requireOwnerOrAdmin(usuarioId,
                "Acesso negado às conversas de outro usuário.");
        List<Mensagem> historico = mensagemRepository
                .findByRemetenteIdOrDestinatarioIdOrderByCriadoEmDesc(usuarioId, usuarioId);

        Map<UUID, Mensagem> ultimaPorContato = new LinkedHashMap<>();
        for (Mensagem msg : historico) {
            UUID outroId = usuarioId.equals(msg.getRemetenteId()) ? msg.getDestinatarioId() : msg.getRemetenteId();
            if (outroId != null && !ultimaPorContato.containsKey(outroId)) {
                ultimaPorContato.put(outroId, msg);
            }
        }

        if (ultimaPorContato.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        Map<UUID, String> nomesPorId = new LinkedHashMap<>();
        for (Usuario usuario : usuarioRepository.findAllById(ultimaPorContato.keySet())) {
            nomesPorId.put(usuario.getId(), usuario.getNome());
        }

        List<ConversaChatDTO> conversas = new ArrayList<>();
        for (Map.Entry<UUID, Mensagem> entry : ultimaPorContato.entrySet()) {
            UUID outroId = entry.getKey();
            Mensagem ultima = entry.getValue();
            conversas.add(new ConversaChatDTO(
                    outroId,
                    nomesPorId.getOrDefault(outroId, "Usuário"),
                    ultima.getConteudo(),
                    ultima.getCriadoEm()));
        }
        return ResponseEntity.ok(conversas);
    }

    @GetMapping("/{usuarioId}/{amigoId}")
    public ResponseEntity<List<Mensagem>> obterMensagens(@PathVariable UUID usuarioId, @PathVariable UUID amigoId) {
        CurrentUserSecurity.requireAnyOwnerOrAdmin(
                "Acesso negado às mensagens entre outros usuários.",
                usuarioId, amigoId);
        List<Mensagem> mensagens = mensagemRepository.findMensagensEntre(usuarioId, amigoId);
        return ResponseEntity.ok(mensagens);
    }
}
