package com.plataforma_academica.plataforma.dto;

import java.util.UUID;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de transferência para criação/atualização de Atividades.
 */
@Data
public class AtividadeDTO {

    private UUID id;

    @NotBlank(message = "Título da atividade é obrigatório")
    @Size(max = 255, message = "Título deve ter no máximo 255 caracteres")
    private String titulo;

    @Size(max = 2000, message = "Descrição deve ter no máximo 2000 caracteres")
    private String descricao;

    @Size(max = 255, message = "Tipo de documento deve ter no máximo 255 caracteres")
    private String tipoDocumentoSubmissao;

    private String dataEntrega;

    @DecimalMin(value = "0.0", message = "Pontuação não pode ser negativa")
    @DecimalMax(value = "1000.0", message = "Pontuação máxima excedida")
    private Double pontos;

    private UUID salaId;
    private UUID autorId;
}

