package com.plataforma_academica.plataforma.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void deveBloquearPathTraversalNoResolve() {
        FileStorageService storage = new FileStorageService(tempDir);

        assertThrows(SecurityException.class, () -> storage.resolveSafePath("../application.properties"));
        assertThrows(SecurityException.class, () -> storage.resolveSafePath("sub/arquivo.png"));
        assertThrows(SecurityException.class, () -> storage.resolveSafePath("..\\segredo.txt"));
    }

    @Test
    void deveRejeitarExtensoesAtivasComoHtmlESvg() {
        FileStorageService storage = new FileStorageService(tempDir);
        MockMultipartFile htmlFile = new MockMultipartFile(
                "file", "evil.html", "text/html", "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));
        MockMultipartFile svgFile = new MockMultipartFile(
                "file", "xss.svg", "image/svg+xml", "<svg onload=alert(1)>".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> storage.storeImage(htmlFile));
        assertThrows(IllegalArgumentException.class, () -> storage.storeDocument(htmlFile));
        assertThrows(IllegalArgumentException.class, () -> storage.storeImage(svgFile));
    }

    @Test
    void deveSalvarImagemPermitidaComNomeAleatorio() {
        FileStorageService storage = new FileStorageService(tempDir);
        MockMultipartFile pngFile = new MockMultipartFile(
                "file", "../../foto.PNG", "image/png", new byte[] { 1, 2, 3, 4 });

        String url = storage.storeImage(pngFile);

        assertNotNull(url);
        assertTrue(url.startsWith("/uploads/"));
        assertTrue(url.endsWith(".png"));
        assertFalse(url.contains(".."));
    }
}
