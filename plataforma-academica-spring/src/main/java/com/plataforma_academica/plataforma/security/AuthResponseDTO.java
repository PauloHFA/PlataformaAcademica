package com.plataforma_academica.plataforma.security;

import java.util.List;
import java.util.UUID;

import com.plataforma_academica.plataforma.model.Admin;
import com.plataforma_academica.plataforma.model.Professor;
import com.plataforma_academica.plataforma.model.Usuario;

/**
 * Resposta padronizada de autenticação contendo JWT assinado e metadados públicos do usuário.
 */
public record AuthResponseDTO(
        String token,
        String tokenType,
        long expiresIn,
        UUID id,
        String nome,
        String email,
        String matricula,
        boolean isProfessor,
        boolean isAdmin,
        List<String> roles) {

    public static AuthResponseDTO from(Usuario usuario, String token, long expiresIn, List<String> roles) {
        String matricula = (usuario instanceof Professor professor) ? professor.getMatricula() : null;
        boolean professorFlag = usuario instanceof Professor || roles.contains("ROLE_PROFESSOR");
        boolean adminFlag = usuario instanceof Admin || roles.contains("ROLE_ADMIN");
        return new AuthResponseDTO(
                token,
                "Bearer",
                expiresIn,
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                matricula,
                professorFlag,
                adminFlag,
                roles);
    }
}
