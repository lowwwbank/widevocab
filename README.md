# 📚 WideVocab — Vocabulary Learning Web App

**WideVocab** is a language learning web service that helps users memorize and retain vocabulary through spaced repetition techniques and interactive exercises.

---

## 🚀 Features

- User registration and authentication
- Profile management
- Personal Dictionary
- Word translations, usage examples, and pronunciation audio
- Spaced repetition-based learning and review
- Real-time progress tracking and statistics

---

## 🧱 Tech Stack

<details>
<summary><strong>Frontend</strong></summary>

- React + TypeScript
- MobX for state management
- TailwindCSS, Framer Motion
- React Router
- Vite
</details>

<details>
<summary><strong>Backend</strong></summary>

- Java 21 + Spring Boot
- PostgreSQL + Flyway
- Redis (for tracking active learning sessions)
- Docker + Docker Compose
</details>

---

## ⚙️ Getting Started (local development)

1. Clone the repository:

```bash
git clone https://gitlab.com/widevocab/widevocab.git
cd widevocab
```

2. Create a `.env` file in the project root based on `.example.env`:

```bash
cp .example.env .env
```

Then fill in the required values (see [Environment Variables](#environment-variables)).

3. Launch the project:

```bash
docker compose up --build
```

Frontend will be available at: http://localhost:3000

---

## 🔐 Environment Variables

| Variable | Required | Default | Description |
|---|---|---|---|
| `POSTGRES_DB` | Yes | — | Database name |
| `POSTGRES_USER` | Yes | — | Database user |
| `POSTGRES_PASSWORD` | Yes | — | Database password |
| `DB_HOST` | No | `db` | Database host (for local Spring Boot run) |
| `DB_PORT` | No | `5432` | Database port (for local Spring Boot run) |
| `YANDEX_API_KEY` | Yes | — | Yandex Cloud API key for translations and TTS |
| `YANDEX_FOLDER_ID` | Yes | — | Yandex Cloud folder ID |
| `YANDEX_DICTIONARY_API_KEY` | No | — | Yandex Dictionary API key for multiple translation variants on word search. If empty, search falls back to single-translation Yandex Translate |
| `MAIL_USERNAME` | Yes | — | SMTP email address for sending verification codes |
| `MAIL_PASSWORD` | Yes | — | SMTP app password |
| `MAIL_HOST` | No | `smtp.gmail.com` | SMTP host |
| `MAIL_PORT` | No | `587` | SMTP port |
| `CORS_EXTRA_ORIGINS` | No | — | Extra CORS origins (comma-separated), added to the default list |
| `GRAFANA_ADMIN_PASSWORD` | Yes (monitoring) | `admin` | Grafana admin password |
| `ACME_EMAIL` | Yes (prod) | — | Email for Let's Encrypt certificate notifications. Required to deploy the prod stack — Traefik passes it to ACME registration |
| `PGADMIN_DEFAULT_PASSWORD` | No | — | PgAdmin password (local dev only) |

#### Where to get YANDEX_API_KEY and YANDEX_FOLDER_ID

To use Yandex Cloud Translate API for word translations and pronunciation audio:

1. Go to https://cloud.yandex.com
2. Create an account (if not already)
3. Create a folder in your cloud dashboard
4. Enable the Translate API
5. Generate an API key in the "API Keys" section
6. Use that API key as `YANDEX_API_KEY`
7. Copy your folder ID from the folder settings and use it as `YANDEX_FOLDER_ID`

#### Where to get YANDEX_DICTIONARY_API_KEY

Yandex Dictionary is a **separate** service (not part of Yandex Cloud). It powers multiple translation variants on word search (e.g. `fire` → `огонь / пламя / стрелять / уволить`).

1. Go to https://yandex.com/dev/dictionary/keys/get/
2. Sign in with a Yandex account, accept the terms
3. The key is issued instantly and is free (10 000 lookups per day per key)
4. Put the value into `YANDEX_DICTIONARY_API_KEY`

If the variable is empty, the backend silently falls back to Yandex Translate (single variant). The integration is optional — search still works without it.

Free tier limit: **10 000 requests/day**. Commercial use is permitted, but the Dictionary's terms of use require a "Powered by Yandex.Dictionary" link wherever results are shown — see https://yandex.com/legal/dictionary_api/en/.

---

## 🔄 CI/CD

The project uses GitLab CI/CD with a self-hosted runner (shell executor).

### Pipeline stages

| Stage | What it does |
|---|---|
| `test` | Backend: `mvn clean test` (Testcontainers). Frontend: `tsc --noEmit` |
| `build` | `docker compose build` (backend + frontend images) |
| `deploy` | `docker compose up -d` on the VPS |

### Branch strategy

| Event | Pipeline |
|---|---|
| MR to `dev` or `main` | `test` (auto) |
| Merge into `dev` | `test` → `build` → `deploy:dev` (auto) |
| Merge into `main` | **nothing** — push to main does not create a pipeline |
| Run Pipeline on `main` (GitLab UI) | `test` → `build` → `deploy:prod` (whole pipeline runs end-to-end) |

Prod is intentionally not auto-deployed: every prod release requires you to open GitLab → Pipelines → Run Pipeline → pick `main`. Inside the pipeline `deploy:prod` runs automatically; `deploy:monitoring` and `deploy:traefik` are gated by `changes:` — they only appear if their compose/config files changed in this release, and run automatically when they do.

### Environments

| Environment | Compose file | URL |
|---|---|---|
| traefik | `compose.traefik.yml` | Reverse proxy (ports 80 + 443) |
| dev | `compose.dev.yml` | `http://dev.widevocab.site` |
| prod | `compose.prod.yml` | `https://widevocab.site` (HTTP redirects to HTTPS) |
| monitoring | `compose.monitoring.yml` | `http://grafana.widevocab.site` |

HTTPS is enabled only for the prod domain via Let's Encrypt (HTTP-01 challenge). Dev and Grafana remain on plain HTTP — no global 80→443 redirect, the redirect lives on the prod-client router only.

Swagger UI:
- Dev: `http://dev.widevocab.site/swagger-ui/index.html`
- Prod: **disabled** (`springdoc.api-docs.enabled=false`, `springdoc.swagger-ui.enabled=false` in `application-prod.properties`)

### GitLab CI/CD Variables

Secrets and configuration are stored in **GitLab > Settings > CI/CD > Variables** (not in the repository):

`POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `YANDEX_API_KEY`, `YANDEX_FOLDER_ID`, `YANDEX_DICTIONARY_API_KEY`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_HOST`, `MAIL_PORT`, `CORS_EXTRA_ORIGINS`, `GRAFANA_ADMIN_PASSWORD`, `ACME_EMAIL`

### First prod deploy (HTTPS via Let's Encrypt)

Before the first `deploy:prod` pipeline you must have:

1. **DNS** — `widevocab.site` A-record pointing to the VPS IP. Verify with `dig widevocab.site +short`.
2. **Open ports** — TCP 80 and 443 reachable from the public internet (Let's Encrypt validates via HTTP-01 on port 80, and renewal does the same every ~60 days).
3. **GitLab CI/CD variable** `ACME_EMAIL` set (Protected, scope: `main`/all).
4. **Traefik redeployed** — the first run after the LE config change requires running `deploy:traefik` manually so the new compose file (websecure entrypoint + ACME resolver + persistent `letsencrypt-data` volume) takes effect.

Then GitLab → Pipelines → Run Pipeline → `main` → Run. Traefik will perform the ACME challenge on first request to `https://widevocab.site` and persist the certificate to the `letsencrypt-data` named volume (do **not** delete this volume — Let's Encrypt rate-limits at 5 duplicate certs per registered domain per week).

### VPS requirements

- Docker + Docker Compose
- Java 21 (for running tests)
- Node.js 22 + Yarn (for frontend TypeScript checks)
- GitLab Runner (shell executor), user `gitlab-runner` added to `docker` group

Setup script: `scripts/setup-runner.sh`

### 📊 Monitoring (Grafana + Loki + Promtail + Prometheus)

The project includes a monitoring stack with logs and metrics.

- **Grafana** — web UI for logs and metrics (port `3002`)
- **Loki** — log storage backend (14-day retention)
- **Promtail** — agent that collects logs from all Docker containers via Docker socket
- **Prometheus** — metrics storage (14-day retention), scrapes `/actuator/prometheus` on dev/prod backends

Promtail automatically labels logs with `environment` (`dev`/`prod`), `container`, and `service`. Prometheus scrapes backend metrics via the `monitoring-public` docker network (internal only — not exposed externally).

**First deploy (on the VPS):**

External docker networks (`traefik-public`, `monitoring-public`) are created **once manually** — they are not managed by the CI pipeline. On a fresh VPS `scripts/setup-runner.sh` does it for you; on an existing VPS run it manually **before** the first pipeline run that uses the new compose files:

```bash
# 1. Create shared external docker networks (once, idempotent)
docker network create traefik-public   2>/dev/null || true
docker network create monitoring-public 2>/dev/null || true

# 2. Deploy Traefik (uses traefik-public)
docker compose -p widevocab-traefik -f compose.traefik.yml up -d

# 3. Deploy monitoring (uses monitoring-public for backend scrape)
docker compose -p widevocab-monitoring -f compose.monitoring.yml up -d
```

Dev/prod backends join `monitoring-public` automatically (declared as external in their compose files). After first deploy, CI pipeline auto-updates stacks when relevant files change.

**Access:** `http://grafana.widevocab.site` (login: `admin`, password: `GRAFANA_ADMIN_PASSWORD`)

**Dashboards (auto-provisioned):**
- **WideVocab Logs** — Loki log explorer with filters by environment/container
- **WideVocab Metrics** — HTTP/JVM/DB + Yandex API + product metrics (auth, study sessions, learned words, word sets)

**Viewing logs in Grafana:**

1. Open Grafana → Explore
2. Select datasource: **Loki**
3. Use label filters: `{environment="dev", container="dev-backend"}`
4. Or use free-text search: `{environment="dev"} |= "ERROR"`

**Viewing metrics in Grafana:**

1. Open Grafana → Dashboards → **WideVocab Metrics**
2. Use the `environment` variable at the top to filter by dev/prod
3. For ad-hoc queries — Explore → datasource **Prometheus**

---

## 📁 Project Structure

```
widevocab/
├── app/                          # Frontend (React + TypeScript + Vite)
├── backend/                      # Backend (Spring Boot + Maven)
│   ├── src/main/java/            # Application code
│   ├── src/main/resources/       # Config, migrations, i18n
│   ├── src/test/                 # Tests (JUnit 5 + Testcontainers)
│   ├── Dockerfile                # Multi-stage build (Maven → JRE)
│   └── pom.xml
├── _docker/
│   ├── client/                   # Frontend Dockerfile + Nginx config
│   └── traefik/                  # Traefik config (for future HTTPS)
├── monitoring/
│   ├── loki-config.yml           # Loki storage config
│   ├── promtail-config.yml       # Promtail scraping config
│   └── grafana-datasources.yml   # Auto-provision Loki datasource
├── scripts/
│   ├── setup-runner.sh           # VPS setup script
│   └── deploy-manual.sh          # Manual deploy script
├── compose.yml                   # Local development
├── compose.dev.yml               # Dev environment (VPS)
├── compose.prod.yml              # Production environment (VPS)
├── compose.monitoring.yml        # Monitoring stack (Grafana + Loki + Promtail)
├── compose.traefik.yml           # Traefik reverse proxy (domain routing)
├── .gitlab-ci.yml                # CI/CD pipeline
├── .example.env                  # Environment variables template
└── README.md
```

---

## 👥 Team

- **Arseniy Kalentyev** — product management, frontend development, UX flows, feature prioritization
- **Alexey Krasnov** — backend development
- **Anastasia Krasnova** — UI/UX design ([Behance](https://www.behance.net/96d27362))

---

## 📌 Notes

- RESTful API
- Multilingual UI (7 languages)
- Redis is used for storing live user learning sessions
- Fully containerized with Docker
- Testcontainers for integration tests (PostgreSQL, Redis)
