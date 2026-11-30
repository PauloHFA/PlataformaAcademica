package com.plataforma_academica.plataforma.controller;

import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller de health check.
 * Endpoint básico (/api/health) é público; diagnósticos internos exigem ROLE_ADMIN
 * e nunca expõem mensagens cruas de exceção JDBC.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("application", "Plataforma Acadêmica");
        health.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(health);
    }

    @GetMapping("/db")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> databaseHealth() {
        Map<String, Object> dbHealth = new HashMap<>();

        try (Connection conn = dataSource.getConnection()) {
            boolean isValid = conn.isValid(2);
            dbHealth.put("status", isValid ? "UP" : "DOWN");
            dbHealth.put("database", "PostgreSQL");
            dbHealth.put("valid", isValid);

            if (!isValid) {
                return ResponseEntity.status(503).body(dbHealth);
            }
            return ResponseEntity.ok(dbHealth);
        } catch (Exception e) {
            log.error("Falha ao verificar saúde do banco de dados", e);
            dbHealth.put("status", "DOWN");
            dbHealth.put("database", "PostgreSQL");
            dbHealth.put("valid", false);
            return ResponseEntity.status(503).body(dbHealth);
        }
    }

    @GetMapping("/info")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "Plataforma Acadêmica");
        info.put("version", "1.0.0");
        info.put("description", "Sistema de gestão acadêmica");
        return ResponseEntity.ok(info);
    }

    @GetMapping("/memory")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> memoryHealth() {
        Runtime runtime = Runtime.getRuntime();
        Map<String, Object> memory = new HashMap<>();

        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;

        memory.put("max", formatBytes(maxMemory));
        memory.put("total", formatBytes(totalMemory));
        memory.put("used", formatBytes(usedMemory));
        memory.put("free", formatBytes(freeMemory));
        memory.put("usage_percent", maxMemory > 0 ? (usedMemory * 100) / maxMemory : 0);

        return ResponseEntity.ok(memory);
    }

    private String formatBytes(long bytes) {
        long mb = bytes / (1024 * 1024);
        return mb + " MB";
    }
}
