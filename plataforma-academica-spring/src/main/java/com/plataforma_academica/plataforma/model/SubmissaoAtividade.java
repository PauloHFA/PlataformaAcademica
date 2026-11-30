package com.plataforma_academica.plataforma.model;

import java.util.UUID;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = { "id", "dataSubmissao", "nota", "recebida" })
@Table(name = "submissaoatividade", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "atividade_id", "aluno_id" })
})
public class SubmissaoAtividade {
    /** Identificador único da submissão. */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    /** Atividade acadêmica associada à submissão. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    /** Aluno responsável pela entrega da submissão. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Usuario aluno;

    /** URL ou caminho físico do documento/arquivo submetido. */
    private String urlDocumento;

    /** Descrição ou observações enviadas pelo aluno. */
    @Column(columnDefinition = "TEXT")
    private String descricao;

    /** Data e hora em que a submissão foi realizada. */
    private LocalDateTime dataSubmissao;

    /** Nota numérica atribuída pelo professor (opcional). */
    private Double nota;

    /** Feedback textual fornecido pelo professor (opcional). */
    @Column(columnDefinition = "TEXT")
    private String feedback;

    /** Data e hora da correção/avaliação pelo professor. */
    private LocalDateTime dataCorrecao;

    /** Flag indicando se a submissão foi recebida pelo sistema/professor. */
    private Boolean recebida = false;

    /** Data e hora do recebimento confirmado. */
    private LocalDateTime dataRecebimento;



    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}