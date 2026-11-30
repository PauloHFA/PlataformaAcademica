package com.plataforma_academica.plataforma.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.plataforma_academica.plataforma.model.Mensagem;

/**
 * Repositório Spring Data JPA para a entidade Mensagem.
 */
@Repository
public interface MensagemRepository extends JpaRepository<Mensagem, UUID> {

    @Query("SELECT m FROM Mensagem m WHERE (m.remetenteId = :usuarioId AND m.destinatarioId = :amigoId) OR (m.remetenteId = :amigoId AND m.destinatarioId = :usuarioId) ORDER BY m.criadoEm ASC")
    List<Mensagem> findMensagensEntre(@Param("usuarioId") UUID usuarioId, @Param("amigoId") UUID amigoId);

    List<Mensagem> findByRemetenteIdOrDestinatarioIdOrderByCriadoEmDesc(UUID remetenteId, UUID destinatarioId);
}
