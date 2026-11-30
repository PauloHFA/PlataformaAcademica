package com.plataforma_academica.plataforma.model;

import java.util.UUID;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = { "id", "titulo", "curtidas" })
@Entity
@Table(name = "postagem")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Postagem {

    /** Identificador único da postagem. */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    /** Título da postagem (exposto no feed). */
    private String titulo;

    /** Conteúdo textual da postagem. */
    private String conteudo;

    /** Autor da postagem. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario autor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plataforma_id")
    private Plataforma plataforma;

    /** Contador de curtidas (denormalizado para performance de feed). */
    private Integer curtidas = 0;

    /** URL da imagem anexada (opcional). */
    private String imagemUrl;



    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}