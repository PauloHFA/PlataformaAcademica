package com.plataforma_academica.plataforma.security;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utilitário centralizado para prevenção de IDOR/BOLA na camada de serviço/controller.
 *
 * Quando a requisição foi autenticada via JWT ({@link AuthenticatedUser} no
 * {@code SecurityContext}), garante que o usuário autenticado é o proprietário do
 * recurso ou possui {@code ROLE_ADMIN}. Caso contrário lança {@link SecurityException}
 * (mapeada para HTTP 403 Forbidden pelo {@code GlobalExceptionHandler}).
 */
public final class CurrentUserSecurity {

    private CurrentUserSecurity() {
    }

    public static Optional<AuthenticatedUser> getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof AuthenticatedUser user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public static void requireOwnerOrAdmin(UUID resourceOwnerId, String errorMessage) {
        getAuthenticatedUser().ifPresent(user -> {
            if (user.isAdmin()) {
                return;
            }
            if (resourceOwnerId == null || !resourceOwnerId.equals(user.id())) {
                throw new SecurityException(errorMessage);
            }
        });
    }

    public static void requireAnyOwnerOrAdmin(String errorMessage, UUID... allowedOwnerIds) {
        getAuthenticatedUser().ifPresent(user -> {
            if (user.isAdmin()) {
                return;
            }
            if (allowedOwnerIds != null) {
                for (UUID allowedId : allowedOwnerIds) {
                    if (allowedId != null && allowedId.equals(user.id())) {
                        return;
                    }
                }
            }
            throw new SecurityException(errorMessage);
        });
    }

    public static void requireOwnerOrProfessorOrAdmin(UUID resourceOwnerId, String errorMessage) {
        getAuthenticatedUser().ifPresent(user -> {
            if (user.isAdmin() || user.isProfessor()) {
                return;
            }
            if (resourceOwnerId == null || !resourceOwnerId.equals(user.id())) {
                throw new SecurityException(errorMessage);
            }
        });
    }
}
