# 🛡️ Guia de Segurança, Banco de Dados e Operação

Este documento detalha o modelo de segurança, o fluxo de autenticação JWT/OAuth2, o versionamento de schema com Flyway e o checklist de operação em produção da **Plataforma Acadêmica**.

---

## 1. Fluxo de Autenticação (JWT Stateless + OAuth2 Exchange Code)

A API utiliza autenticação **JWT HS256 stateless** gerenciada por `JwtService` e validada em cada requisição por `JwtAuthenticationFilter`.

```mermaid
sequenceDiagram
    participant C as Cliente (Angular)
    participant API as Backend (Spring Security)
    participant DB as PostgreSQL

    C->>API: POST /api/usuarios/login (email, senha)
    API->>DB: Busca usuário e valida hash BCrypt
    DB-->>API: Usuário válido
    API-->>C: 200 OK { id, nome, email, roles, token (JWT HS256) }
    C->>C: AuthService salva token e dados sanitizados no localStorage
    C->>API: GET /api/saladeaula (Authorization: Bearer <token>)
    API->>API: JwtAuthenticationFilter valida assinatura e expiração
    API->>API: Popula SecurityContext com AuthenticatedUser(id, email, roles)
    API-->>C: 200 OK [ ... ]
```

### Login Social OAuth2 Seguro
No fluxo OAuth2 (habilitado via profile `oauth`), o `OAuth2LoginSuccessHandler` **nunca** expõe o JWT nem dados sensíveis na URL:
1. Emite um código temporário de uso único (`OAuth2ExchangeCodeService`) e redireciona para `/login?oauth_code=<code>`.
2. O Angular chama `POST /api/auth/oauth2/exchange` enviando `{ "code": "<code>" }`.
3. O backend invalida o código após o primeiro uso e devolve o JWT assinado no corpo da resposta.

---

## 2. Matriz de Controle de Acesso (RBAC + Anti-IDOR)

### Regras de Rota (`SecurityConfig.java`)

| Rota / Método | Acesso | Observação |
| :--- | :--- | :--- |
| `POST /api/usuarios/login`, `/cadastro`, `/api/professores/login`, `/cadastro`, `/api/v1/identity/usuarios`, `/api/auth/oauth2/exchange` | Público | Cadastro bloqueia auto-atribuição de `ROLE_ADMIN` e aplica BCrypt obrigatório |
| `GET /api/usuarios/confirmar-email`, `/api/health`, `/actuator/health`, `/uploads/**` | Público | `/uploads/**` protegido contra Path Traversal |
| `GET /v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html` | Público (configurável) | Desabilitável via `SWAGGER_ENABLED=false` |
| `/api/health/**`, `/actuator/**` | `ROLE_ADMIN` | Informações de memória, banco e Actuator restritas |
| `GET /api/submissaoatividade/atividade/{id}`, `PUT .../corrigir/{id}`, `PUT .../{id}/recebida` | `ROLE_PROFESSOR` ou `ROLE_ADMIN` | Protegido por `@PreAuthorize` |
| Demais rotas `/api/**` | Autenticado (JWT válido) | Retorna `401 Unauthorized` sem token válido |

### Proteção contra IDOR / BOLA (`CurrentUserSecurity.java`)
Além da autenticação JWT, operações sensíveis validam se `AuthenticatedUser.id()` corresponde ao dono do recurso (ou se o usuário possui `ROLE_ADMIN`), retornando **`403 Forbidden`** em caso de violação:

- **Postagens:** publicar em nome de outro usuário, editar ou excluir postagem de terceiros.
- **Comentários:** comentar em nome de outro usuário, editar ou excluir comentário de terceiros (sem permitir sobrescrever o autor).
- **Amizades:** solicitar amizade em nome de terceiros; aceitar/recusar restrito ao destinatário; remover restrito aos dois participantes.
- **Notificações:** listar, contar não lidas ou marcar como lida restrito ao proprietário.
- **Perfis:** criar ou atualizar restrito ao próprio usuário.
- **Mensagens Diretas:** enviar mensagem apenas com `remetenteId == token.id`; listar conversas e histórico restrito aos participantes.
- **Submissões de Atividades:** enviar apenas no próprio nome; consulta de submissões de aluno restrita ao próprio aluno, professor ou admin.
- **Salas e Atividades:** criar/editar/excluir salas e atividades exige ser o criador/professor autenticado.

---

## 3. Upload Seguro de Arquivos

- **`FileStorageService`:** valida extensão e tipo MIME real (imagens ou documentos permitidos), rejeita nomes contendo `..`, `/` ou `\`, gera nome aleatório UUID e persiste apenas após validações de negócio.
- **`FileController` (`GET /uploads/{filename}`):** normaliza o caminho com `.normalize()`, verifica `filePath.startsWith(UPLOAD_ROOT)`, bloqueia arquivos ativos inline e envia `X-Content-Type-Options: nosniff`.

---

## 4. Banco de Dados e Migrações com Flyway

- O schema é versionado em `plataforma-academica-spring/src/main/resources/db/migration/V1__init_schema.sql`.
- O Hibernate roda com `spring.jpa.hibernate.ddl-auto=validate` por padrão: se uma entidade JPA divergir do banco, a aplicação falha no startup antes de aceitar tráfego.
- `spring.flyway.baseline-on-migrate=true` permite conectar a bancos legados já existentes sem perda de dados.

### Como criar uma nova migração
1. Crie um novo arquivo em `src/main/resources/db/migration/`, por exemplo `V2__adicionar_coluna_exemplo.sql`.
2. **Nunca altere** `V1__init_schema.sql` após aplicada em ambientes compartilhados (o Flyway valida checksum).
3. Rode `./mvnw test -Dtest=FlywaySchemaValidationTest` para validar que a migração executa do zero e passa em `ddl-auto=validate`.

---

## 5. Variáveis de Ambiente e Checklist de Produção

Consulte o arquivo modelo [`.env.example`](../.env.example).

| Variável | Obrigatória em Prod | Padrão | Descrição |
| :--- | :---: | :--- | :--- |
| `DB_URL` | Sim | `jdbc:postgresql://localhost:5432/plataforma_academica` | URL JDBC PostgreSQL |
| `DB_USERNAME` | Sim | `postgres` | Usuário do banco |
| `DB_PASSWORD` | Sim | *(vazio)* | Senha do banco (nunca commitar) |
| `JWT_SECRET` | Sim | *(efêmero em dev)* | Chave HMAC-SHA256 com **mínimo 32 bytes** |
| `JWT_EXPIRATION_MS` | Não | `86400000` (24h) | Tempo de expiração do JWT em ms |
| `CORS_ALLOWED_ORIGINS` | Sim | `http://localhost:4200,http://localhost:5173` | Origens permitidas separadas por vírgula |
| `FRONTEND_URL` | Sim | `http://localhost:4200` | URL pública do frontend (links de e-mail/OAuth) |
| `FLYWAY_ENABLED` | Não | `true` | Ativa execução automática de migrações |
| `JPA_DDL_AUTO` | Não | `validate` | Mantenha `validate` em produção |
| `SWAGGER_ENABLED` | Não | `true` | Recomenda-se `false` em produção pública |
| `MAIL_HOST` / `MAIL_PORT` / `MAIL_USERNAME` / `MAIL_PASSWORD` | Opcional | — | SMTP para envio de confirmação de e-mail |

### Checklist antes de ir para Produção
- [ ] Definir `JWT_SECRET` aleatório com pelo menos 32 caracteres (ex.: `openssl rand -base64 48`).
- [ ] Definir `DB_PASSWORD` forte e restringir acesso de rede ao PostgreSQL.
- [ ] Configurar `CORS_ALLOWED_ORIGINS` e `FRONTEND_URL` com os domínios HTTPS reais.
- [ ] Definir `SWAGGER_ENABLED=false` caso a documentação não deva ficar pública.
- [ ] Verificar HTTPS/TLS no proxy reverso (Nginx/Cloudflare/Load Balancer) e backup do volume `pgdata` + `uploads_data`.

---

## 6. Pipeline CI/CD, GHCR e Deploy Automatizado

A plataforma conta com uma pipeline completa em GitHub Actions composta por três workflows e Dependabot:

- **CI ([`.github/workflows/ci.yml`](../.github/workflows/ci.yml)):** valida backend (`./mvnw test` + `package`), frontend (`tsc --noEmit`, ESLint, Karma/Jasmine e `npm run build`) e sobe a stack completa via `docker compose up -d --build` para executar smoke tests reais em `/api/health`, `/v3/api-docs`, `/` e no proxy reverso `/api/health` do Nginx.
- **Security ([`.github/workflows/security.yml`](../.github/workflows/security.yml)):** executa **CodeQL** (Java e TypeScript) e **Trivy** (dependências, segredos e configurações Docker) a cada push/PR na `main` e semanalmente às segundas-feiras.
- **CD ([`.github/workflows/cd.yml`](../.github/workflows/cd.yml)):** na `main` ou em tags `v*.*.*`, reexecuta o `ci.yml`, constrói e publica as imagens Docker no **GitHub Container Registry (GHCR)** usando o próprio `GITHUB_TOKEN` (sem secrets extras), escaneia as imagens publicadas com Trivy e cria automaticamente uma **GitHub Release** quando o gatilho é uma tag semântica.

### Como ativar o Deploy Automático via SSH (Opcional)
O job `deploy` em `cd.yml` fica **desativado por padrão** até que o servidor esteja provisionado. Para ativá-lo:

1. No servidor de destino, copie `docker-compose.prod.yml` e configure o arquivo `.env` em `/opt/plataforma-academica` (ou outro diretório de sua preferência).
2. No GitHub, acesse **Settings → Environments → `production`** (ou **Settings → Secrets and variables → Actions**) e configure:
   - **Repository/Environment Variable:**
     - `DEPLOY_ENABLED` = `true`
     - `DEPLOY_PATH` = `/opt/plataforma-academica` *(opcional, padrão `/opt/plataforma-academica`)*
   - **Secrets:**
     - `DEPLOY_HOST`: IP ou domínio do servidor
     - `DEPLOY_USER`: usuário SSH com permissão no Docker
     - `DEPLOY_SSH_KEY`: chave privada SSH (PEM/OpenSSH)
     - `DEPLOY_PORT`: porta SSH *(opcional, padrão `22`)*
3. A cada push aprovado na `main`, o workflow fará login no GHCR no servidor remoto e executará `docker compose -f docker-compose.prod.yml pull && docker compose -f docker-compose.prod.yml up -d --remove-orphans`.
