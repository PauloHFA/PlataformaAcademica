# 📚 Plataforma Acadêmica Integrada

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-19%20SSR-red)](https://angular.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Migrations-Flyway-cc0200)](https://flywaydb.org/)
[![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088ff)](.github/workflows/ci.yml)
[![CD](https://img.shields.io/badge/CD-GHCR%20%26%20Release-2ea44f)](.github/workflows/cd.yml)
[![Security](https://img.shields.io/badge/Security-CodeQL%20%26%20Trivy-6f42c1)](.github/workflows/security.yml)

Plataforma digital fullstack desenvolvida para integrar **professores e alunos** em um ambiente acadêmico colaborativo: salas de aula virtuais, atividades com entrega de arquivos e correção, dashboard de desempenho e frequência, feed social com Markdown, comentários, chat privado, amizades e comunidades.

---

## 📌 Sumário

- [Visão Geral e Funcionalidades](#-visão-geral-e-funcionalidades)
- [Arquitetura do Sistema](#️-arquitetura-do-sistema)
- [Stack Tecnológica](#-stack-tecnológica)
- [Estrutura do Repositório](#-estrutura-do-repositório)
- [Como Executar](#-como-executar)
  - [Opção 1: Docker Compose (Recomendado)](#opção-1-docker-compose-recomendado)
  - [Opção 2: Execução Local (Desenvolvimento)](#opção-2-execução-local-desenvolvimento)
- [URLs e Portas](#-urls-e-portas)
- [Principais Endpoints da API](#-principais-endpoints-da-api)
- [Segurança e Qualidade](#-segurança-e-qualidade)
- [Testes, Lint e Pipeline CI/CD](#-testes-lint-e-pipeline-cicd)
- [Documentação Complementar](#-documentação-complementar)
- [Equipe e Licença](#-equipe-e-licença)

---

## ✨ Visão Geral e Funcionalidades

### 🎓 Gestão Acadêmica
- **Salas de Aula Virtuais:** criação por professores com código de convite único (`codigoSala`), gestão de membros e solicitações de entrada (aprovação/rejeição).
- **Atividades e Submissões:** publicação de atividades com prazo, pontuação e anexo; envio de entregas pelos alunos com upload validado; correção com nota, feedback e controle de recebimento.
- **Frequência e Dashboard:** registro de presença por sala/data (com unicidade por aluno/sala/dia) e painel analítico com médias, submissões e gráficos (`Chart.js`).

### 💬 Rede Social e Colaboração
- **Feed Acadêmico:** postagens com suporte a Markdown + destaque de sintaxe, imagens, curtidas e filtros (*Todas*, *Amigos*, *Mais Curtidas*).
- **Comentários e Artigos:** comentários vinculados a postagens, salas ou atividades; publicação e edição de artigos acadêmicos.
- **Amizades, Comunidades e Chat:** solicitações de amizade bidirecionais sem duplicidade, comunidades temáticas, notificações com polling resiliente e mensagens diretas (chat flutuante).

### 🎨 Experiência do Usuário (Angular 19 SSR)
- **Server-Side Rendering (SSR)** compatível com navegação protegida via `authGuard` e `professorGuard`.
- **Lazy Loading** em todas as 21 rotas da aplicação e bundle inicial otimizado (~514 kB raw / ~138 kB transfer).
- **Notificações Toast Acessíveis** (`aria-live="polite"`, sem `window.alert`), alternância de tema claro/escuro, Modo Foco e Paleta de Comandos.

---

## 🏗️ Arquitetura do Sistema

```mermaid
flowchart LR
    User["Navegador / Cliente"] --> FE["Frontend Angular 19 SSR\n(:4200 dev | :4000 Docker)"]
    FE -- "HTTP REST + Bearer JWT\n/api/*" --> API["Backend Spring Boot 3.5\n(:8090)"]
    FE -- "WebSocket STOMP /ws" --> API
    API --> SEC["Spring Security\nJWT HS256 + RBAC + IDOR"]
    SEC --> SVC["Services + Bean Validation\n@Transactional + Pageable"]
    SVC --> DB[("PostgreSQL 16\nSchema Flyway V1")]
    SVC --> FS["Armazenamento de Uploads\nFileStorageService (/uploads)"]
    API --> DOCS["OpenAPI 3 / Swagger UI\n/swagger-ui.html"]
```

---

## 🔧 Stack Tecnológica

| Camada | Tecnologias |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 3.5.16, Spring Web, Spring Data JPA (Hibernate 6), Spring Security (JWT HS256 + OAuth2 Client), Spring WebSocket (STOMP/SockJS), Bean Validation, Spring Boot Actuator, SpringDoc OpenAPI 2.8 |
| **Banco de Dados** | PostgreSQL 16 (produção/Docker), H2 em memória (testes automatizados), Flyway (`V1__init_schema.sql` + `ddl-auto=validate`) |
| **Frontend** | Angular 19 (Standalone Components + SSR Express), TypeScript 5.7, RxJS 7, Angular Material/CDK, Chart.js, Marked + Highlight.js Core |
| **Qualidade & DevOps** | JUnit 5 + Mockito + MockMvc + Spring Security Test (283 testes), Karma/Jasmine (31 specs), Cypress 13, ESLint 9 + Prettier, Docker multi-stage (JRE 21 + Nginx unprivileged) + Docker Compose, GitHub Actions CI/CD (GHCR, Release, CodeQL, Trivy, Dependabot) |

---

## 📁 Estrutura do Repositório

```text
ProjetoFinal/
├── .github/
│   ├── workflows/
│   │   ├── ci.yml                        # CI: Maven tests + Angular lint/tsc/test/build + Docker smoke
│   │   ├── cd.yml                        # CD: Quality Gate -> Build/Push GHCR -> Release -> Deploy SSH
│   │   └── security.yml                  # Segurança: CodeQL (Java & TS) + Trivy (vuln/secret/IaC)
│   └── dependabot.yml                    # Atualizações semanais (Maven, npm, Docker, GitHub Actions)
├── docker-compose.yml                    # Build local PostgreSQL + Backend + Frontend (Nginx proxy)
├── docker-compose.prod.yml               # Produção usando imagens publicadas no GHCR
├── .env.example                          # Modelo de variáveis de ambiente
├── docs/                                 # Documentação de arquitetura, DDD, testes e segurança
│   ├── SECURITY_AND_OPERATIONS.md        # Guia de segurança (JWT, RBAC, IDOR), Flyway e Docker
│   ├── TESTING_GUIDE.md                  # Estratégia e execução de testes
│   ├── REFATORACAO_UUID.md               # Histórico da padronização de IDs UUID
│   ├── landing-page-design-guide.md      # Direção visual da landing page
│   ├── architecture/                     # ADRs, Context Map, ER/UML, DDD e Sagas
│   ├── domain/                           # Contextos delimitados (Academic, Identity, Social)
│   └── quality/                          # Padrões de código e testes
├── plataforma-academica-spring/          # Backend Spring Boot 3.5 (Java 21)
│   ├── Dockerfile                        # Build multi-stage JDK 21 -> JRE 21 (non-root)
│   ├── pom.xml
│   ├── README.md                         # Documentação detalhada do backend
│   └── src/
│       ├── main/java/.../plataforma/
│       │   ├── config/                   # SecurityConfig, JpaConfig, OpenApiConfig, CORS, WebSocket
│       │   ├── security/                 # JwtService, JwtAuthenticationFilter, CurrentUserSecurity
│       │   ├── controller/               # Controllers REST (/api/*)
│       │   ├── service/                  # Regras de negócio, FileStorageService, transações
│       │   ├── repository/               # Repositórios Spring Data JPA
│       │   ├── model/                    # Entidades JPA (UUID)
│       │   ├── dto/ & mapper/            # DTOs validados (@Valid) e mapeadores
│       │   └── exception/                # GlobalExceptionHandler (400/403/404/409/500)
│       ├── main/resources/
│       │   ├── application.properties
│       │   └── db/migration/V1__init_schema.sql
│       └── test/                         # 40 classes de teste (283 testes)
└── plataforma-academica-angular/         # Frontend Angular 19
    ├── Dockerfile                        # Build multi-stage Node 22 -> Nginx unprivileged (:4000)
    ├── nginx.conf                        # SPA fallback + proxy reverso /api, /uploads e /ws -> backend:8090
    ├── eslint.config.mjs & .prettierrc   # Linting e formatação
    ├── package.json
    ├── README.md                         # Documentação detalhada do frontend
    └── src/
        ├── environments/                 # environment.ts e environment.prod.ts
        └── app/
            ├── components/               # Componentes standalone + ToastContainer
            ├── services/                 # AuthService, ToastService e clients HTTP
            ├── guards/                   # authGuard e professorGuard
            ├── interceptors/             # Interceptor JWT + tratamento 401
            ├── models/                   # Contratos TypeScript + PageResponse<T>
            └── pipes/                    # MarkdownPipe e TimeAgoPipe
```

---

## 🚀 Como Executar

### Opção 1: Docker Compose (Recomendado)

Pré-requisitos: **Docker** e **Docker Compose**.

```bash
# 1. Clone o repositório
git clone git@github.com:PauloHFA/PlataformaAcademica.git
cd PlataformaAcademica

# 2. Crie o arquivo .env a partir do exemplo e defina senhas fortes
cp .env.example .env
# Edite POSTGRES_PASSWORD e JWT_SECRET (mínimo 32 caracteres)

# 3. Suba PostgreSQL + Backend (com Flyway) + Frontend (Nginx :4000 com proxy para /api)
docker compose up -d --build

# Ou, em produção, utilize diretamente as imagens publicadas no GHCR:
# docker compose -f docker-compose.prod.yml pull && docker compose -f docker-compose.prod.yml up -d

# 4. Acompanhe os logs (opcional)
docker compose logs -f
```

> Na primeira subida, o Flyway cria automaticamente todas as 26 tabelas e índices via `V1__init_schema.sql` e o Hibernate valida o schema (`ddl-auto=validate`).

### Opção 2: Execução Local (Desenvolvimento)

Pré-requisitos: **Java 21+**, **Node.js 22+**, **PostgreSQL 16+** (ou 15+).

#### 1. Banco de Dados
Crie o banco `plataforma_academica` no PostgreSQL:
```sql
CREATE DATABASE plataforma_academica;
```

#### 2. Backend (Spring Boot)
Configure as variáveis de ambiente obrigatórias (`DB_PASSWORD` e `JWT_SECRET`) e inicie o servidor:

```powershell
# PowerShell (Windows)
cd plataforma-academica-spring
$env:DB_URL="jdbc:postgresql://localhost:5432/plataforma_academica"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha_do_postgres"
$env:JWT_SECRET="uma-chave-secreta-local-com-mais-de-32-caracteres-123456"
.\mvnw.cmd spring-boot:run
```

```bash
# Bash (Linux/macOS)
cd plataforma-academica-spring
export DB_URL="jdbc:postgresql://localhost:5432/plataforma_academica"
export DB_USERNAME="postgres"
export DB_PASSWORD="sua_senha_do_postgres"
export JWT_SECRET="uma-chave-secreta-local-com-mais-de-32-caracteres-123456"
./mvnw spring-boot:run
```

#### 3. Frontend (Angular)
```bash
cd plataforma-academica-angular
npm ci --legacy-peer-deps
npm start
```

---

## 🌐 URLs e Portas

| Serviço | Ambiente Local | Docker Compose |
| :--- | :--- | :--- |
| **Frontend (Angular)** | `http://localhost:4200` | `http://localhost:4000` |
| **Backend API** | `http://localhost:8090/api` | `http://localhost:8090/api` |
| **Swagger UI (OpenAPI)** | `http://localhost:8090/swagger-ui.html` | `http://localhost:8090/swagger-ui.html` |
| **OpenAPI JSON** | `http://localhost:8090/v3/api-docs` | `http://localhost:8090/v3/api-docs` |
| **Healthcheck Público** | `http://localhost:8090/api/health` | `http://localhost:8090/api/health` |

---

## 📡 Principais Endpoints da API

A documentação interativa completa está disponível em `/swagger-ui.html` (use o botão **Authorize** para informar `Bearer <token>`).

| Domínio | Endpoints Principais | Paginação |
| :--- | :--- | :--- |
| **Autenticação** | `POST /api/usuarios/login`, `POST /api/usuarios/cadastro`, `POST /api/professores/login`, `POST /api/professores/cadastro`, `POST /api/auth/oauth2/exchange`, `GET /api/usuarios/confirmar-email` | — |
| **Usuários & Perfis** | `GET /api/usuarios`, `GET /api/usuarios/{id}`, `GET/POST/PUT /api/perfis` | `GET /api/usuarios/paginado` |
| **Salas de Aula** | `GET /api/saladeaula`, `POST /api/saladeaula/criar/{criadorId}`, `GET /api/saladeaula/{id}`, `POST /api/saladeaula/{salaId}/atividade/criar/{creatorId}` | `GET /api/saladeaula/paginado` |
| **Submissões** | `POST /api/submissaoatividade/atividade/{atividadeId}/aluno/{alunoId}`, `GET /api/submissaoatividade/atividade/{atividadeId}`, `PUT /api/submissaoatividade/corrigir/{submissaoId}` | — |
| **Feed & Comentários** | `GET/POST /api/postagens`, `POST /api/postagens/{id}/curtir`, `GET/POST/PUT/DELETE /api/comentario` | `GET /api/postagens/paginado` |
| **Artigos & Comunidades** | `GET/POST/PUT/DELETE /api/artigos`, `GET/POST/DELETE /api/comunidades` | `GET /api/artigos/paginado`, `GET /api/comunidades/paginado` |
| **Social & Chat** | `POST /api/amizades`, `PATCH /api/amizades/{id}/resposta`, `POST /api/mensagens/enviar`, `GET /api/mensagens/conversas/{usuarioId}` | — |
| **Dashboard & Frequência** | `GET /api/dashboard/aluno/{alunoId}/sala/{salaId}`, `POST /api/frequencia/registrar` | — |

> Todos os endpoints `/paginado` aceitam `?page=0&size=20&sort=campo,asc` com limite máximo de `100` itens por página (`max-page-size=100`).

---

## 🛡️ Segurança e Qualidade

- **Autenticação Stateless JWT (HS256):** tokens assinados em `JwtService`, validados por `JwtAuthenticationFilter` e gerenciados no frontend por `AuthService` + interceptor HTTP (que envia `Authorization` apenas para `environment.apiUrl` e encerra a sessão em `401`).
- **RBAC e Proteção contra IDOR/BOLA:** endpoints administrativos e docentes protegidos por roles (`ROLE_PROFESSOR`, `ROLE_ADMIN`) e verificação de propriedade em serviços/controllers via `CurrentUserSecurity` (impede ler/editar/excluir postagens, comentários, perfis, amizades, notificações, submissões ou mensagens de terceiros).
- **Upload Seguro:** `FileStorageService` + `FileController` validam MIME/extensão permitida e bloqueiam *Path Traversal* (`../`, separadores e escapes fora de `uploads/`), servindo arquivos com `X-Content-Type-Options: nosniff`.
- **Validação e Tratamento Global de Erros:** Bean Validation (`@Valid`) nos DTOs e `GlobalExceptionHandler` retornando códigos HTTP semânticos (`400`, `403`, `404`, `409`, `500`) sem vazar stack traces.
- **Migrações Controladas:** Flyway versiona o banco (`V1__init_schema.sql`) com `spring.jpa.hibernate.ddl-auto=validate`.

Mais detalhes em [docs/SECURITY_AND_OPERATIONS.md](docs/SECURITY_AND_OPERATIONS.md).

---

## 🧪 Testes, Lint e Pipeline CI/CD

### Backend (283 testes — 40 classes)
```bash
cd plataforma-academica-spring
./mvnw test
```
Inclui testes unitários de serviços, `@WebMvcTest` de controllers, testes de integração com H2, validação de schema Flyway (`FlywaySchemaValidationTest`), segurança JWT/RBAC (`SecurityConfigIntegrationTest`), IDOR e Bean Validation (`IdorAndValidationIntegrationTest`), paginação (`PaginationIntegrationTest`) e OpenAPI (`OpenApiIntegrationTest`).

### Frontend (31 specs + TypeScript + ESLint + Build)
```bash
cd plataforma-academica-angular
npx tsc --noEmit           # Verificação de tipos
npm run lint               # ESLint 9 (TypeScript + templates + acessibilidade)
npm run format:check       # Verificação Prettier
npm run test:unit:ci       # Testes unitários Karma/Jasmine (ChromeHeadless)
npm run build              # Build de produção (dist/projeto-final/browser)
```

### Pipeline CI/CD (GitHub Actions + GHCR)

```mermaid
flowchart LR
    PR["PR / Push"] --> CI["CI: Backend (283 tests)\n+ Frontend (tsc/lint/31 specs/build)"]
    CI --> SMOKE["Docker Compose\nBuild & HTTP Smoke Tests"]
    PR --> SEC["Security Scan\nCodeQL + Trivy (FS/Secrets/IaC)"]
    SMOKE -- "Push em main ou tag v*.*.*" --> GHCR["Build & Push Imagens\nghcr.io + Trivy Image Scan"]
    GHCR -- "Tag v*.*.*" --> REL["GitHub Release\nNotas automáticas"]
    GHCR -- "main + DEPLOY_ENABLED=true" --> DEP["Deploy SSH\ndocker-compose.prod.yml"]
```

| Workflow | Gatilhos | O que executa |
| :--- | :--- | :--- |
| [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | PR (`main`/`develop`), push (`develop`), `workflow_call`, manual | Testes Maven + artefatos Surefire, `tsc`/ESLint/unit tests/build Angular e smoke test real da stack Docker Compose (`:8090/api/health`, `/v3/api-docs`, `:4000/` e proxy `/api/health`) |
| [`.github/workflows/cd.yml`](.github/workflows/cd.yml) | Push em `main`, tags `v*.*.*`, manual | Roda o `ci.yml` como quality gate, publica imagens em `ghcr.io/<owner>/plataforma-academica-{backend,frontend}`, escaneia as imagens com Trivy, cria **GitHub Release** em tags semânticas e faz **deploy SSH opcional** em produção |
| [`.github/workflows/security.yml`](.github/workflows/security.yml) | Push/PR em `main`, semanal (segundas 06h UTC), manual | Análise estática **CodeQL** (Java e TypeScript) + **Trivy** (vulnerabilidades, segredos vazados e misconfigurações Docker/IaC) com upload SARIF para a aba *Security* |
| [`.github/dependabot.yml`](.github/dependabot.yml) | Semanal (segundas 06h BRT) | PRs automáticos de atualização para Maven, npm, Dockerfiles e GitHub Actions |

#### Publicar uma nova Release versionada
```bash
git tag v1.0.0
git push paulo v1.0.0
```
Ao enviar a tag, o workflow `cd.yml` executa todo o quality gate, publica as imagens `:v1.0.0`, `:1.0.0` e `:1.0` no GHCR e cria automaticamente a Release no GitHub com instruções de deploy. Para ativar o deploy automático via SSH em servidor próprio, consulte [docs/SECURITY_AND_OPERATIONS.md](docs/SECURITY_AND_OPERATIONS.md).

---

## 📚 Documentação Complementar

- [Guia de Segurança, Flyway e Operação (Docker)](docs/SECURITY_AND_OPERATIONS.md)
- [Documentação do Backend (Spring Boot)](plataforma-academica-spring/README.md)
- [Documentação do Frontend (Angular 19 SSR)](plataforma-academica-angular/README.md)
- [Resumo Executivo do Projeto](RESUMO_PROJETO.md)
- [Configuração de Login Social (OAuth2)](CONFIGURACAO_LOGIN_SOCIAL.md) e [Guia Rápido OAuth2](INSTRUCOES_OAUTH_RAPIDO.md)
- [Guia de Testes](docs/TESTING_GUIDE.md)
- [Arquitetura DDD & Context Map](docs/architecture/context-map.md) | [Diagrama ER/UML](docs/architecture/database-er-uml.md)
- [Guia Visual da Landing Page](docs/landing-page-design-guide.md)

---

## 👨‍💻 Equipe e Licença

| Nome | Matrícula | Papel |
| :--- | :--- | :--- |
| **Rafael Victor** | 03351641 | Desenvolvedor |
| **Rhian Pablo** | 03347356 | Desenvolvedor |
| **Paulo Henrique Ferreira de Albuquerque** | — | Desenvolvedor Fullstack, Arquitetura & Documentação |

**Instituição:** Centro Universitário Maurício de Nassau (UNINASSAU) — Disciplina de Arquitetura de Software.  
Distribuído sob a licença **MIT** — consulte [LICENSE](LICENSE).
