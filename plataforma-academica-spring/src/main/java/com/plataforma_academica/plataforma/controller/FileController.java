package com.plataforma_academica.plataforma.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST responsável por servir arquivos enviados de forma segura,
 * prevenindo Path Traversal, MIME sniffing e XSS via arquivos ativos.
 */
@RestController
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);
    private static final Path UPLOAD_ROOT = Paths.get("uploads").toAbsolutePath().normalize();

    @GetMapping("/uploads/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        if (filename == null || filename.isBlank()
                || filename.contains("..")
                || filename.contains("/")
                || filename.contains("\\")
                || filename.contains("\0")) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Path filePath = UPLOAD_ROOT.resolve(filename).normalize();
            if (!filePath.startsWith(UPLOAD_ROOT)) {
                log.warn("Tentativa de Path Traversal bloqueada");
                return ResponseEntity.badRequest().build();
            }

            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String lower = filename.toLowerCase(Locale.ROOT);
            String contentType = "application/octet-stream";
            boolean inlineAllowed = false;

            if (lower.endsWith(".png")) {
                contentType = "image/png";
                inlineAllowed = true;
            } else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
                contentType = "image/jpeg";
                inlineAllowed = true;
            } else if (lower.endsWith(".gif")) {
                contentType = "image/gif";
                inlineAllowed = true;
            } else if (lower.endsWith(".webp")) {
                contentType = "image/webp";
                inlineAllowed = true;
            } else if (lower.endsWith(".pdf")) {
                contentType = "application/pdf";
                inlineAllowed = true;
            }

            String safeFileName = filePath.getFileName().toString();
            ContentDisposition disposition = (inlineAllowed ? ContentDisposition.inline() : ContentDisposition.attachment())
                    .filename(safeFileName)
                    .build();

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(resource);
        } catch (Exception e) {
            log.error("Erro ao servir arquivo de upload", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
