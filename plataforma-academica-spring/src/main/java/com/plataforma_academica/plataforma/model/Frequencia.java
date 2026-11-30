package com.plataforma_academica.plataforma.model;

import java.util.UUID;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = { "id", "data", "presente" })
@Table(name = "frequencia", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "aluno_id", "sala_id", "data" })
})
public class Frequencia {

    /** Identificador único do registro de frequência. */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    /** Aluno cuja frequência está sendo registrada. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Usuario aluno;

    /** Sala de aula onde a chamada/frequencia ocorreu. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sala_id", nullable = false)
    private SaladeAula salaDeAula;

    /** Data da aula/frequência. */
    @Column(nullable = false)
    private LocalDate data;

    /** Indicador se o aluno esteve presente (true) ou ausente (false). */
    @Column(nullable = false)
    private Boolean presente;

    /** Justificativa opcional para ausências (texto livre). */
    @Column(columnDefinition = "TEXT")
    private String justificativa;


    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}
