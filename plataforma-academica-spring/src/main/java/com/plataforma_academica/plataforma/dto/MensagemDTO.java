package com.plataforma_academica.plataforma.dto;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de transferência para Mensagens Diretas.
 * 
 * Camada: Presentation / DTO (Social Context)
 * 
 * @see Mensagem
 */
public class MensagemDTO {
    @NotNull(message = "ID do remetente é obrigatório")
    private UUID remetenteId;

    @NotNull(message = "ID do destinatário é obrigatório")
    private UUID destinatarioId;

    @NotBlank(message = "Conteúdo da mensagem é obrigatório")
    @Size(max = 4000, message = "Mensagem deve ter no máximo 4000 caracteres")
    private String conteudo;

    public MensagemDTO() {
    }

    public UUID getRemetenteId() {
        return remetenteId;
    }

    public void setRemetenteId(UUID remetenteId) {
        this.remetenteId = remetenteId;
    }

    public UUID getDestinatarioId() {
        return destinatarioId;
    }

    public void setDestinatarioId(UUID destinatarioId) {
        this.destinatarioId = destinatarioId;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }
}
