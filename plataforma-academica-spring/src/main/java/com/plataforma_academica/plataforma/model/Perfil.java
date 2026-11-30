package com.plataforma_academica.plataforma.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "perfis")
@DiscriminatorValue("PERFIL")
@Data
@EqualsAndHashCode(callSuper = true)
public class Perfil extends Usuario {

    @Lob
    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(length = 300)
    private String curso;
}