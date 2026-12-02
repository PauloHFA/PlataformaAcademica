package com.plataforma_academica.plataforma.model;

import java.util.UUID;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import com.plataforma_academica.plataforma.academic.infrastructure.adapter.out.persistence.SalaMembroEntity;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = { "id", "nome", "codigoSala" })
@Table(name = "sala_de_aula")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class SaladeAula {
    /** Identificador único da sala. */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    /** Nome da sala (ex: "POO 2024.1"). */
    private String nome;

    /** Código único para compartilhamento (ex: "A7X9K2M5"). */
    @Column(unique = true, nullable = false, length = 8)
    private String codigoSala;

    /** Código da sala (ex: "MAT-101"). */
    @Column(nullable = false)
    private String codigo;

    /** Criador (professor) da sala. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criador_id", nullable = false)
    private Usuario criador;

    // 2. Membros da Sala (Relação Many-to-Many)
    // Usamos uma tabela de junção para mapear a relação de que um usuário pode
    // estar em várias salas.
    @OneToMany(mappedBy = "sala", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SalaMembroEntity> membros = new ArrayList<>(); // Lista de membros/alunos

    @Transient
    private List<Usuario> usuarios = new ArrayList<>();

    public void setCodigoSala(String codigoSala) {
        this.codigoSala = codigoSala;
        if (this.codigo == null && codigoSala != null) {
            this.codigo = codigoSala;
        }
    }

    public List<Usuario> getUsuarios() {
        if (usuarios == null) {
            usuarios = new ArrayList<>();
        }
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios != null ? new ArrayList<>(usuarios) : new ArrayList<>();
    }

    public List<UUID> getUsuarioIds() {
        if (membros == null) {
            return List.of();
        }
        return membros.stream().map(SalaMembroEntity::getUsuarioId).collect(java.util.stream.Collectors.toList());
    }

    // 3. Atividades da Sala (Relação One-to-Many)
    // Uma sala tem muitas atividades
    @OneToMany(mappedBy = "salaDeAula", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("atividades")
    private List<Atividade> atividades;

    // 4. Comentários da Sala (Relação One-to-Many Generalizada)
    // Comentários feitos diretamente no feed/timeline da sala de aula.
    @OneToMany(mappedBy = "saladeAula", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("comentarios-sala")
    private List<Comentario> comentarios;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (codigoSala == null && codigo != null) {
            codigoSala = codigo;
        } else if (codigo == null && codigoSala != null) {
            codigo = codigoSala;
        }
    }
}