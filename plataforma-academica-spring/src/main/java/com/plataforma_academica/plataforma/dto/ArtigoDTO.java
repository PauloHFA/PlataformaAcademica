package com.plataforma_academica.plataforma.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO de transferência para criação/atualização de Artigos.
 */
@Data
public class ArtigoDTO {

    private UUID id;

    @NotBlank(message = "Título do artigo é obrigatório")
    @Size(max = 255, message = "Título deve ter no máximo 255 caracteres")
    private String titulo;

    @NotBlank(message = "Conteúdo do artigo é obrigatório")
    private String conteudo;

    // InformaÃ§Ãµes resumidas do autor
    private UUID autorId;
    private String autorNome;

    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;
}

