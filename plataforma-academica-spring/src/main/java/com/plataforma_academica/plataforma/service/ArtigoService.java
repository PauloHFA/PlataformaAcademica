package com.plataforma_academica.plataforma.service;

import java.util.UUID;

import com.plataforma_academica.plataforma.dto.ArtigoDTO;
import com.plataforma_academica.plataforma.model.Artigo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ArtigoService {
    Artigo criar(ArtigoDTO artigoDTO);
    Artigo editar(UUID id, ArtigoDTO dto);
    void deletar(UUID id, UUID solicitanteId);
    Artigo buscarPorId(UUID id);
    List<Artigo> listarTodos();
    Page<Artigo> listarTodos(Pageable pageable);
    List<Artigo> listarPorAutor(UUID autorId);
}
