package com.plataforma_academica.plataforma.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de transferência para Salas de Aula.
 */
@Data
public class SalaDeAulaDTO {
    private UUID id;

    @NotBlank(message = "Nome da sala é obrigatório")
    @Size(max = 255, message = "Nome da sala deve ter no máximo 255 caracteres")
    private String nome;
    private UUID criadorId; // evita enviar Usuario inteiro
    private List<UUID> membrosIds; // lista simples
    private List<UUID> atividadesIds; // leve
}

