package com.plataforma_academica.plataforma.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO de transferência para criação/atualização de Comunidades.
 */
@Data
public class ComunidadeDTO {

    private UUID id;

    @NotBlank(message = "Nome da comunidade é obrigatório")
    @Size(max = 255, message = "Nome deve ter no máximo 255 caracteres")
    private String nome;

    @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres")
    private String descricao;

    private LocalDateTime criadoEm;

    private UUID donoId;
}
