package com.plataforma_academica.plataforma.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.plataforma_academica.plataforma.model.Postagem;

/**
 * Repositório Spring Data JPA para a entidade Postagem.
 */
@Repository
public interface PostagemRepository extends JpaRepository<Postagem, UUID> {
    List<Postagem> findByTituloContainingIgnoreCase(String titulo);

    List<Postagem> findByAutorIdIn(Collection<UUID> autorIds);

    List<Postagem> findTop10ByOrderByCurtidasDesc();
}
