package com.plataforma_academica.plataforma.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Serviço centralizado de armazenamento seguro de arquivos enviados.
 * Aplica allowlist estrita de extensões/MIME, bloqueia Path Traversal
 * e utiliza streaming para evitar exaustão de heap.
 */
@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(
            ".png", ".jpg", ".jpeg", ".gif", ".webp");

    private static final Set<String> ALLOWED_DOCUMENT_EXTENSIONS = Set.of(
            ".pdf", ".doc", ".docx", ".zip", ".txt", ".png", ".jpg", ".jpeg", ".gif", ".webp");

    private static final Set<String> ALLOWED_IMAGE_MIMES = Set.of(
            "image/png", "image/jpeg", "image/gif", "image/webp");

    private static final Set<String> ALLOWED_DOCUMENT_MIMES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/zip",
            "application/x-zip-compressed",
            "text/plain",
            "image/png",
            "image/jpeg",
            "image/gif",
            "image/webp",
            "application/octet-stream");

    private final Path uploadRoot;

    public FileStorageService() {
        this(Paths.get("uploads"));
    }

    public FileStorageService(Path uploadRoot) {
        this.uploadRoot = uploadRoot.toAbsolutePath().normalize();
    }

    public String storeImage(MultipartFile file) {
        return store(file, ALLOWED_IMAGE_EXTENSIONS, ALLOWED_IMAGE_MIMES);
    }

    public String storeDocument(MultipartFile file) {
        return store(file, ALLOWED_DOCUMENT_EXTENSIONS, ALLOWED_DOCUMENT_MIMES);
    }

    public Path resolveSafePath(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Nome de arquivo inválido");
        }
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\") || filename.contains("\0")) {
            throw new SecurityException("Caminho de arquivo inválido");
        }
        Path resolved = uploadRoot.resolve(filename).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw new SecurityException("Acesso negado fora do diretório de uploads");
        }
        return resolved;
    }

    private String store(MultipartFile file, Set<String> allowedExtensions, Set<String> allowedMimes) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Arquivo excede o limite máximo permitido de 10 MB");
        }

        String originalName = file.getOriginalFilename();
        String extension = extractSafeExtension(originalName);
        if (!allowedExtensions.contains(extension)) {
            throw new IllegalArgumentException("Tipo de arquivo não permitido: " + extension);
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            String normalizedMime = contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
            if (!allowedMimes.contains(normalizedMime)) {
                throw new IllegalArgumentException("MIME type não permitido: " + normalizedMime);
            }
        }

        try {
            Files.createDirectories(uploadRoot);
            String generatedFilename = UUID.randomUUID() + extension;
            Path targetPath = resolveSafePath(generatedFilename);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/" + generatedFilename;
        } catch (IOException e) {
            throw new RuntimeException("Falha ao salvar arquivo enviado", e);
        }
    }

    private String extractSafeExtension(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException("Nome de arquivo obrigatório");
        }
        // Remove qualquer componente de diretório antes de extrair a extensão
        String baseName = Paths.get(originalName).getFileName().toString();
        int dotIndex = baseName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == baseName.length() - 1) {
            throw new IllegalArgumentException("Extensão de arquivo obrigatória");
        }
        return baseName.substring(dotIndex).toLowerCase(Locale.ROOT);
    }
}
