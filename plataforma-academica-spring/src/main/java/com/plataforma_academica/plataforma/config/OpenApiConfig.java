package com.plataforma_academica.plataforma.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Configuração OpenAPI 3 / Swagger UI com suporte à autenticação Bearer JWT.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI plataformaAcademicaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Plataforma Acadêmica API")
                        .version("1.0.0")
                        .description("API REST da Plataforma Acadêmica com autenticação JWT stateless, RBAC, "
                                + "salas virtuais, atividades, submissões, feed social e paginação.")
                        .contact(new Contact().name("Equipe Plataforma Acadêmica")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Informe o token JWT retornado por /api/usuarios/login ou /api/professores/login")));
    }
}
