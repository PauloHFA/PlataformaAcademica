package com.plataforma_academica.plataforma.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configurações globais do Spring MVC.
 * CORS é centralizado via {@link CorsConfig} integrado ao Spring Security,
 * e arquivos enviados são servidos com validação via {@code FileController}.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
}
