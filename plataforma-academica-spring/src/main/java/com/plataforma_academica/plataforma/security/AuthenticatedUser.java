package com.plataforma_academica.plataforma.security;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * Representa o usuário autenticado extraído do JWT e armazenado no {@code SecurityContext}.
 */
public record AuthenticatedUser(
        UUID id,
        String email,
        List<String> roles) {

    public boolean isAdmin() {
        return roles != null && roles.contains("ROLE_ADMIN");
    }

    public boolean isProfessor() {
        return roles != null && roles.contains("ROLE_PROFESSOR");
    }

    public Collection<? extends GrantedAuthority> toAuthorities() {
        if (roles == null || roles.isEmpty()) {
            return List.of(new SimpleGrantedAuthority("ROLE_ALUNO"));
        }
        return roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }
}
