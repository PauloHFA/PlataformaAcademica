package com.plataforma_academica.plataforma.dto;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FrequenciaRequestDTO {
    @NotNull(message = "ID do aluno é obrigatório")
    private UUID alunoId;

    @NotNull(message = "ID da sala é obrigatório")
    private UUID salaId;

    @NotNull(message = "Data da frequência é obrigatória")
    private LocalDate data;

    @NotNull(message = "Indicador de presença é obrigatório")
    private Boolean presente;

    @Size(max = 1000, message = "Justificativa deve ter no máximo 1000 caracteres")
    private String justificativa;
}
