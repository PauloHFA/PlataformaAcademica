package com.plataforma_academica.plataforma.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plataforma_academica.plataforma.model.Admin;
import com.plataforma_academica.plataforma.model.Professor;
import com.plataforma_academica.plataforma.model.Usuario;

/**
 * Serviço de geração e validação de tokens JWT (HS256 / RFC 7519)
 * utilizando HMAC-SHA256 com comparação de assinatura em tempo constante.
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final byte[] secretKey;
    private final long expirationMs;
    private final ObjectMapper objectMapper;

    public JwtService(
            @Value("${app.jwt.secret:}") String configuredSecret,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMs,
            ObjectMapper objectMapper) {
        this.expirationMs = expirationMs;
        this.objectMapper = objectMapper;

        if (configuredSecret == null || configuredSecret.trim().getBytes(StandardCharsets.UTF_8).length < 32) {
            byte[] randomKey = new byte[32];
            new SecureRandom().nextBytes(randomKey);
            this.secretKey = randomKey;
            log.warn("JWT_SECRET não configurado ou menor que 32 bytes. Usando chave efêmera aleatória para esta execução. Configure a variável de ambiente JWT_SECRET em produção.");
        } else {
            this.secretKey = configuredSecret.trim().getBytes(StandardCharsets.UTF_8);
        }
    }

    public List<String> resolveRoles(Usuario usuario) {
        List<String> roles = new ArrayList<>();
        if (usuario instanceof Admin) {
            roles.add("ROLE_ADMIN");
        }
        if (usuario instanceof Professor) {
            roles.add("ROLE_PROFESSOR");
        }
        if (roles.isEmpty()) {
            roles.add("ROLE_ALUNO");
        }
        return List.copyOf(roles);
    }

    public String generateToken(Usuario usuario) {
        return generateToken(usuario.getId(), usuario.getEmail(), resolveRoles(usuario));
    }

    public String generateToken(UUID userId, String email, List<String> roles) {
        try {
            long nowEpochSeconds = Instant.now().getEpochSecond();
            long expEpochSeconds = nowEpochSeconds + Math.max(60L, expirationMs / 1000L);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", userId.toString());
            payload.put("email", email);
            payload.put("roles", roles);
            payload.put("iat", nowEpochSeconds);
            payload.put("exp", expEpochSeconds);

            String encodedHeader = URL_ENCODER.encodeToString(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
            String encodedPayload = URL_ENCODER.encodeToString(
                    objectMapper.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8));

            String signingInput = encodedHeader + "." + encodedPayload;
            byte[] signature = sign(signingInput);
            String encodedSignature = URL_ENCODER.encodeToString(signature);

            return signingInput + "." + encodedSignature;
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar token JWT", e);
        }
    }

    public Optional<AuthenticatedUser> parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }

        try {
            String headerJson = new String(URL_DECODER.decode(parts[0]), StandardCharsets.UTF_8);
            Map<String, Object> header = objectMapper.readValue(headerJson, new TypeReference<>() {});
            if (!"HS256".equals(header.get("alg"))) {
                return Optional.empty();
            }

            String signingInput = parts[0] + "." + parts[1];
            byte[] expectedSignature = sign(signingInput);
            byte[] providedSignature = URL_DECODER.decode(parts[2]);

            if (!MessageDigest.isEqual(expectedSignature, providedSignature)) {
                return Optional.empty();
            }

            String payloadJson = new String(URL_DECODER.decode(parts[1]), StandardCharsets.UTF_8);
            Map<String, Object> claims = objectMapper.readValue(payloadJson, new TypeReference<>() {});

            Object expObj = claims.get("exp");
            if (!(expObj instanceof Number expNum) || expNum.longValue() < Instant.now().getEpochSecond()) {
                return Optional.empty();
            }

            Object subObj = claims.get("sub");
            Object emailObj = claims.get("email");
            if (!(subObj instanceof String sub) || !(emailObj instanceof String email)) {
                return Optional.empty();
            }

            UUID userId = UUID.fromString(sub);
            List<String> roles = new ArrayList<>();
            Object rolesObj = claims.get("roles");
            if (rolesObj instanceof List<?> rawRoles) {
                for (Object role : rawRoles) {
                    if (role instanceof String roleStr && !roleStr.isBlank()) {
                        roles.add(roleStr);
                    }
                }
            }
            if (roles.isEmpty()) {
                roles.add("ROLE_ALUNO");
            }

            return Optional.of(new AuthenticatedUser(userId, email, List.copyOf(roles)));
        } catch (Exception e) {
            log.debug("Token JWT inválido ou expirado");
            return Optional.empty();
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    private byte[] sign(String signingInput) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secretKey, HMAC_ALGORITHM));
        return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
    }
}
