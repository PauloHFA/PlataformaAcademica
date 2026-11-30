package com.plataforma_academica.plataforma.model;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = { "id", "nome" })
@Entity
@Table(name = "plataforma")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Plataforma {
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    private String nome;

    @JsonIgnore
    @OneToMany(mappedBy = "plataforma")
    private List<Usuario> usuarios;

    @JsonIgnore
    @OneToMany(mappedBy = "plataforma")
    private List<Postagem> postagens;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}
