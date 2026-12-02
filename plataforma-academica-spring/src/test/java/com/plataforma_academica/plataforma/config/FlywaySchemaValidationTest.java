package com.plataforma_academica.plataforma.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Valida que a migração Flyway V1__init_schema.sql executa do zero em modo PostgreSQL
 * e satisfaz 100% da validação do Hibernate (spring.jpa.hibernate.ddl-auto=validate).
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:flyway_validate_db;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class FlywaySchemaValidationTest {

    @Autowired
    private Flyway flyway;

    @Test
    void flywayMigrationV1_DeveExecutarEValidarComHibernateValidate() {
        assertNotNull(flyway);
        assertEquals("1", flyway.info().current().getVersion().getVersion());
    }
}
