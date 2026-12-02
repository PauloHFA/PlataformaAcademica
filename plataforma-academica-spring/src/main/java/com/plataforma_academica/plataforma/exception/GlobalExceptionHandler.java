package com.plataforma_academica.plataforma.exception;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.persistence.EntityNotFoundException;

/**
 * Manipulador global de exceções REST com mapeamento semântico de status HTTP,
 * proteção contra NullPointerException em mensagens nulas e logging via SLF4J.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ ResourceNotFoundException.class, EntityNotFoundException.class, NoResourceFoundException.class })
    public ResponseEntity<Map<String, String>> handleNotFound(Exception ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), "Recurso não encontrado");
    }

    @ExceptionHandler({
            BadRequestException.class,
            IllegalArgumentException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<Map<String, String>> handleBadRequest(Exception ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), "Requisição inválida");
    }

    @ExceptionHandler({ IllegalStateException.class, DataIntegrityViolationException.class })
    public ResponseEntity<Map<String, String>> handleConflict(RuntimeException ex) {
        String message = ex instanceof DataIntegrityViolationException
                ? "Conflito de integridade de dados"
                : ex.getMessage();
        return buildError(HttpStatus.CONFLICT, message, "Conflito ao processar operação");
    }

    @ExceptionHandler({ SecurityException.class, AccessDeniedException.class })
    public ResponseEntity<Map<String, String>> handleForbidden(RuntimeException ex) {
        return buildError(HttpStatus.FORBIDDEN, ex.getMessage(), "Acesso negado");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> errors.put(err.getField(),
                        err.getDefaultMessage() != null ? err.getDefaultMessage() : "Valor inválido"));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleOther(Exception ex) {
        log.error("Erro interno não tratado", ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, null, "Erro interno do servidor");
    }

    private ResponseEntity<Map<String, String>> buildError(HttpStatus status, String rawMessage, String fallback) {
        String safeMessage = (rawMessage != null && !rawMessage.isBlank()) ? rawMessage : fallback;
        Map<String, String> body = new HashMap<>();
        body.put("error", safeMessage);
        return ResponseEntity.status(status).body(body);
    }
}
