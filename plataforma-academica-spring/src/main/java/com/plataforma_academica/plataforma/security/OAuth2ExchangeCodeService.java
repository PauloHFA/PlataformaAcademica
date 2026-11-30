package com.plataforma_academica.plataforma.security;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/**
 * Gerencia códigos temporários de uso único (TTL 60s) para troca segura
 * após retorno do fluxo OAuth2, evitando exposição de PII ou tokens na query string.
 */
@Service
public class OAuth2ExchangeCodeService {

    private static final long CODE_TTL_SECONDS = 60L;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private record Entry(UUID userId, Instant expiresAt) {
    }

    private final ConcurrentHashMap<String, Entry> store = new ConcurrentHashMap<>();

    public String issueCode(UUID userId) {
        cleanupExpired();
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String code = URL_ENCODER.encodeToString(bytes);
        store.put(code, new Entry(userId, Instant.now().plusSeconds(CODE_TTL_SECONDS)));
        return code;
    }

    public Optional<UUID> consumeCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        Entry entry = store.remove(code.trim());
        if (entry == null || entry.expiresAt().isBefore(Instant.now())) {
            return Optional.empty();
        }
        return Optional.of(entry.userId());
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        store.entrySet().removeIf(e -> e.getValue().expiresAt().isBefore(now));
    }
}
