package com.plataforma_academica.plataforma.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de transferência para Postagens no feed social.
 */
@Data
public class PostagemDTO {

    private UUID id;

    @NotBlank(message = "Título da postagem é obrigatório")
    @Size(max = 255, message = "Título deve ter no máximo 255 caracteres")
    private String titulo;

    @Size(max = 5000, message = "Conteúdo deve ter no máximo 5000 caracteres")
    private String conteudo;

    private UUID autorId;
    private UUID plataformaId;
    private String imagemUrl;
}
