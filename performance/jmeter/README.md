# ⚡ Testes de Carga com Apache JMeter

Esta pasta contém o plano de teste de carga em **Apache JMeter 5.6.3** para a **Plataforma Acadêmica**, pronto para execução via Docker (sem necessidade de instalar o JMeter localmente) e com geração automática do **Dashboard HTML interativo**.

---

## 🎯 O que o plano avalia (`plataforma-academica-load.jmx`)

1. **Setup Thread Group (idempotente):**
   - Garante a existência do usuário de carga (`POST /api/usuarios/cadastro`).
   - Realiza login (`POST /api/usuarios/login`), extrai `token` (JWT HS256) e `id` (UUID) e publica em propriedades globais para todas as threads virtuais.
2. **Carga Principal (mix realista 80/20):**
   - **Leituras públicas e autenticadas paginadas:**
     - `GET /api/health`
     - `GET /api/postagens/paginado?page=0&size=20`
     - `GET /api/saladeaula/paginado?page=0&size=20`
     - `GET /api/artigos/paginado?page=0&size=20`
     - `GET /api/comunidades/paginado?page=0&size=20`
     - `GET /api/usuarios/paginado?page=0&size=20`
   - **20% Escrita CRUD autenticada (com limpeza automática):**
     - `POST /api/postagens` (`201 Created`) → `GET /api/postagens/{id}` (`200 OK`) → `DELETE /api/postagens/{id}` (`204 No Content`), validando JWT + IDOR + transação PostgreSQL sem poluir o banco.
   - **10% Login concorrente (`POST /api/usuarios/login`):**
     - Mede o impacto real do hash **BCrypt** + emissão de JWT sob concorrência.

---

## 🚀 Como Executar

### 1. Suba a aplicação (Docker Compose ou Spring Boot local na porta `8090`)
```bash
docker compose up -d --build
```

### 2. Execute o teste de carga

#### Windows (PowerShell)
```powershell
# Smoke (5 usuarios, 20s) - validacao rapida
.\performance\jmeter\run-load-test.ps1 -Profile smoke

# Load (50 usuarios, 60s) - carga concorrente padrao
.\performance\jmeter\run-load-test.ps1 -Profile load

# Stress (150 usuarios, 90s) - encontra gargalos
.\performance\jmeter\run-load-test.ps1 -Profile stress

# Parametros customizados
.\performance\jmeter\run-load-test.ps1 -Profile load -Users 80 -RampUp 20 -Duration 120 -TargetPort 8090
```

#### Linux / macOS (Bash)
```bash
bash performance/jmeter/run-load-test.sh smoke
bash performance/jmeter/run-load-test.sh load
bash performance/jmeter/run-load-test.sh stress
```

---

## 📊 Perfis Disponíveis

| Perfil | Usuários Virtuais | Ramp-up | Duração | Objetivo |
| :--- | :---: | :---: | :---: | :--- |
| `smoke` | 5 | 5s | 20s | Validar fluxo JWT, endpoints e conectividade (`0%` erro) |
| `load` | 50 | 15s | 60s | Medir throughput (req/s) e latência (`p90`/`p95`/`p99`) em carga nominal |
| `stress` | 150 | 30s | 90s | Identificar saturação de HikariCP, Tomcat, CPU (BCrypt) ou PostgreSQL |

Os resultados e o dashboard HTML são salvos em `performance/jmeter/results/<perfil>-<timestamp>/report/index.html` (ignorado pelo Git).

