# 🎨 Plataforma Acadêmica — Frontend (Angular 19 SSR)

[![Angular](https://img.shields.io/badge/Angular-19%20SSR-red)](https://angular.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.7-3178c6)](https://www.typescriptlang.org/)
[![ESLint](https://img.shields.io/badge/ESLint-9-4b32c3)](eslint.config.mjs)
[![Prettier](https://img.shields.io/badge/Prettier-Configured-f7b93e)](.prettierrc)

Frontend da **Plataforma Acadêmica Integrada**, construído com **Angular 19** (Standalone Components + Server-Side Rendering com Express), lazy loading em todas as rotas, autenticação JWT com route guards e notificações toast acessíveis.

---

## 🏗️ Arquitetura e Recursos

- **Angular 19 Standalone + SSR:** renderização server-side com proteção `isPlatformBrowser` em todos os acessos a `localStorage` e DOM, além de headers de segurança em `src/server.ts`.
- **Lazy Loading & Performance:** todas as 21 rotas em `src/app/app.routes.ts` usam `loadComponent`, `MarkdownPipe` importa apenas linguagens seletivas do `highlight.js/lib/core` e listas principais utilizam `trackBy` — bundle inicial de **~514 kB raw (~138 kB transfer)**.
- **Autenticação e Guards:** `AuthService` gerencia sessão JWT (incluindo verificação de expiração, troca de código OAuth2 e logout completo), protegido por `authGuard`, `professorGuard` e `authAndLoggingInterceptor` (envia `Authorization: Bearer` somente para `environment.apiUrl` e encerra sessão em `401`).
- **UX & Acessibilidade:** `ToastService` + `ToastContainerComponent` (`aria-live="polite"`, `role="status"`/`role="alert"`), modais com `role="dialog"` / `aria-modal="true"` e fechamento via `Escape`, links externos com `rel="noopener noreferrer"` e suporte a tema claro/escuro + Modo Foco.
- **Ambientes:** configuração centralizada em `src/environments/environment.ts` (`http://localhost:8090/api`) e `src/environments/environment.prod.ts` (com `fileReplacements` no `angular.json`).

---

## 📁 Estrutura de Pastas

```text
src/
├── environments/
│   ├── environment.ts             # API local (http://localhost:8090/api)
│   └── environment.prod.ts        # API produção (/api)
├── app/
│   ├── components/                # Telas standalone, navegação e ToastContainerComponent
│   ├── services/                  # AuthService, ToastService, PostagemService, SalaService, etc.
│   ├── guards/                    # authGuard e professorGuard
│   ├── interceptors/              # auth-and-logging.interceptor.ts
│   ├── models/                    # Interfaces TypeScript (IDs UUID string + PageResponse<T>)
│   ├── pipes/                     # MarkdownPipe e TimeAgoPipe
│   └── app.routes.ts              # 21 rotas lazy-loaded
├── server.ts                      # Servidor Express SSR endurecido
├── styles.css & styles-tokens.css # Design tokens, animações e tema claro/escuro
└── index.html                     # Carrega fontes e Material Icons
```

---

## 🚀 Desenvolvimento

Pré-requisitos: **Node.js 22+** e **npm 10+**.

```bash
# Instalar dependências
npm ci --legacy-peer-deps

# Iniciar servidor de desenvolvimento (http://localhost:4200)
npm start
```

> Certifique-se de que o backend Spring Boot esteja rodando em `http://localhost:8090`.

---

## 🧪 Scripts de Qualidade, Testes e Build

| Comando | Descrição |
| :--- | :--- |
| `npm start` | Servidor de desenvolvimento em `http://localhost:4200` |
| `npx tsc --noEmit` | Verificação estrita de tipos TypeScript |
| `npm run lint` | Executa ESLint 9 (TypeScript + templates Angular + acessibilidade) |
| `npm run format` | Formata código com Prettier (`src/**/*.{ts,html,css}`) |
| `npm run format:check` | Verifica formatação sem alterar arquivos |
| `npm run test:unit:ci` | Executa os **31 testes unitários** (Karma/Jasmine em ChromeHeadless) |
| `npm run build` | Build de produção (`dist/projeto-final/browser`) servido pelo Nginx no Docker |
| `npm run serve:ssr:ProjetoFinal` | Executa o servidor SSR compilado (`node dist/projeto-final/server/server.mjs`) |
| `npm run cypress:run` | Executa testes E2E Cypress |

---

## 📚 Documentação Relacionada

- [README Principal do Projeto](../README.md)
- [Guia de Segurança, Flyway e Docker](../docs/SECURITY_AND_OPERATIONS.md)
- [Guia Visual da Landing Page](../docs/landing-page-design-guide.md)
- [Documentação dos Testes Cypress](cypress/README.md)
