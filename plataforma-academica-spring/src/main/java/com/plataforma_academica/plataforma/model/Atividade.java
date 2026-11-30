package com.plataforma_academica.plataforma.model;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = { "id", "titulo", "dataEntrega" })
@Table(name = "atividade")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Atividade {
    /** Identificador único da atividade. */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    /** Título da atividade. */
    private String titulo;

    /** Descrição detalhada da atividade. */
    private String descricao;

    /** Tipo de documento esperado para submissão (PDF, Link, ZIP, etc.). */
    private String tipoDocumentoSubmissao;

    /** Data limite para entrega da atividade. */
    private LocalDate dataEntrega;

    /** Pontuação máxima atribuída à atividade. */
    private Double pontos;

    /** URL do documento anexado pelo professor. */
    private String documentoUrl;

    /**
     * Comentários associados à atividade (feed de discussão).
     * Cascade ALL garante que comentários sejam removidos com a atividade.
     */
    @OneToMany(mappedBy = "atividade", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("comentarios-atividade")
    private List<Comentario> comentarios;

    /**
     * Autor da atividade (tipicamente um professor).
     * 
     * @see Usuario
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    /**
     * Sala de aula à qual a atividade pertence.
     * 
     * @see SaladeAula
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sala_id", nullable = false)
    @JsonBackReference("atividades")
    private SaladeAula salaDeAula;

    // Submissões de alunos são persistidas via SubmissaoAtividade
    // (entidade separada para evitar acoplamento direto aqui).


    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}