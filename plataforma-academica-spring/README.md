# 🔧 Plataforma Acadêmica — Backend API (Spring Boot)

[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-Enabled-cc0200)](https://flywaydb.org/)
[![OpenAPI](https://img.shields.io/badge/OpenAPI-3.0%20Swagger-85ea2d)](http://localhost:8090/swagger-ui.html)

API REST da **Plataforma Acadêmica Integrada**, construída com **Java 21** e **Spring Boot 3.5.16**, com autenticação stateless JWT, proteção RBAC e anti-IDOR, migrações versionadas com Flyway, paginação `Pageable`, validação Bean Validation e documentação OpenAPI/Swagger UI.

---

## 🏗️ Arquitetura e Pacotes

```text
src/main/
├── java/com/plataforma_academica/plataforma/
│   ├── config/          # SecurityConfig, JpaConfig, OpenApiConfig, CorsConfig, WebSocketConfig
│   ├── security/        # JwtService, JwtAuthenticationFilter, AuthenticatedUser, CurrentUserSecurity
│   ├── controller/      # Controllers REST (/api/* e /uploads/*)
│   ├── service/         # Regras de negócio, transações (@Transactional) e FileStorageService
│   ├── repository/      # Repositórios Spring Data JPA (UUID)
│   ├── model/           # Entidades JPA com @Getter/@Setter e constraints UNIQUE
│   ├── dto/ & mapper/   # DTOs com Bean Validation (@Valid) e mapeadores estáticos
│   ├── exception/       # GlobalExceptionHandler (400/403/404/409/500)
│   ├── health/          # Health indicators customizados
│   ├── academic/        # Submódulo DDD acadêmico
│   └── identity/        # Submódulo DDD de identidade
└── resources/
    ├── application.properties
    └── db/migration/
        └── V1__init_schema.sql   # Schema completo (26 tabelas + FKs + índices)
```

---

## 🚀 Como Executar

### Pré-requisitos
- **Java 21+**
- **PostgreSQL 15/16** com banco `plataforma_academica` criado

### Variáveis de Ambiente

```powershell
# PowerShell
$env:DB_URL="jdbc:postgresql://localhost:5432/plataforma_academica"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha"
$env:JWT_SECRET="chave-secreta-com-pelo-menos-32-caracteres-aleatorios"
.\mvnw.cmd spring-boot:run
```

```bash
# Bash
export DB_URL="jdbc:postgresql://localhost:5432/plataforma_academica"
export DB_USERNAME="postgres"
export DB_PASSWORD="sua_senha"
export JWT_SECRET="chave-secreta-com-pelo-menos-32-caracteres-aleatorios"
./mvnw spring-boot:run
```

- **Base URL:** `http://localhost:8090`
- **Swagger UI:** `http://localhost:8090/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8090/v3/api-docs`
- **Healthcheck:** `http://localhost:8090/api/health`

> O endpoint `/api/seed` é carregado **exclusivamente** quando o profile `dev` está ativo (`-Dspring-boot.run.profiles=dev`) e exige requisição `POST`.

---

## 📡 Resumo de Endpoints

| Grupo | Rotas Principais |
| :--- | :--- |
| **Autenticação** | `POST /api/usuarios/login`, `POST /api/usuarios/cadastro`, `POST /api/professores/login`, `POST /api/professores/cadastro`, `POST /api/auth/oauth2/exchange`, `GET /api/usuarios/confirmar-email` |
| **Usuários** | `GET /api/usuarios`, `GET /api/usuarios/paginado`, `GET /api/usuarios/{id}` |
| **Perfis** | `GET /api/perfis`, `POST /api/perfis`, `PUT /api/perfis/{id}`, `GET /api/perfis/usuario/{usuarioId}`, `GET /api/perfis/curso/{curso}` |
| **Salas de Aula** | `GET /api/saladeaula`, `GET /api/saladeaula/paginado`, `POST /api/saladeaula/criar/{criadorId}`, `GET /api/saladeaula/{id}`, `DELETE /api/saladeaula/{id}/usuario/{userId}`, `POST /api/saladeaula/{salaId}/atividade/criar/{creatorId}` |
| **Atividades & Submissões** | `GET/POST/PUT/DELETE /atividades/**`, `POST /api/submissaoatividade/atividade/{atividadeId}/aluno/{alunoId}`, `GET /api/submissaoatividade/atividade/{atividadeId}`, `PUT /api/submissaoatividade/corrigir/{submissaoId}`, `PUT /api/submissaoatividade/{submissaoId}/recebida` |
| **Feed & Comentários** | `GET /api/postagens`, `GET /api/postagens/paginado`, `POST /api/postagens`, `POST /api/postagens/{id}/curtir`, `GET/POST/PUT/DELETE /api/comentario` |
| **Artigos & Comunidades** | `GET /api/artigos`, `GET /api/artigos/paginado`, `POST/PUT/DELETE /api/artigos`, `GET /api/comunidades`, `GET /api/comunidades/paginado`, `POST/DELETE /api/comunidades` |
| **Amizades & Mensagens** | `POST /api/amizades`, `PATCH /api/amizades/{id}/resposta`, `DELETE /api/amizades/{id}`, `POST /api/mensagens/enviar`, `GET /api/mensagens/conversas/{usuarioId}`, `GET /api/mensagens/{usuarioId}/{amigoId}` |
| **Dashboard, Frequência & Arquivos** | `GET /api/dashboard/aluno/{alunoId}/sala/{salaId}`, `POST /api/frequencia/registrar`, `GET /uploads/{filename}` |

---

## 🧪 Testes Automatizados (283 testes — 40 classes)

Os testes executam em memória com **H2** (`application-test.properties`), sem precisar de PostgreSQL externo:

```bash
# Executar toda a suíte
./mvnw test

# Executar testes específicos de segurança, Flyway, paginação e OpenAPI
./mvnw test -Dtest=FlywaySchemaValidationTest,SecurityConfigIntegrationTest,IdorAndValidationIntegrationTest,PaginationIntegrationTest,OpenApiIntegrationTest
```

## 🐳 Docker

```bash
docker build -t plataforma-academica-backend .
```
Consulte o [`docker-compose.yml`](../docker-compose.yml) na raiz para subir o stack completo com PostgreSQL e Frontend SSR.
