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
| `MAIL_USERNAME` | Yes | — | SMTP email address for sending verification codes |
| `MAIL_PASSWORD` | Yes | — | SMTP app password |
| `MAIL_HOST` | No | `smtp.gmail.com` | SMTP host |
| `MAIL_PORT` | No | `587` | SMTP port |
| `CORS_EXTRA_ORIGINS` | No | — | Extra CORS origins (comma-separated), added to the default list |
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
| Merge into `main` | `test` → `build` → `deploy:prod` (manual button) |

### Environments

| Environment | Compose file | Ports |
|---|---|---|
| dev | `compose.dev.yml` | Frontend: `:3001`, Backend: `:8081`, DB: `:5433` |
| prod | `compose.prod.yml` | Frontend: `:3000`, Backend: `:8080` |

### GitLab CI/CD Variables

Secrets and configuration are stored in **GitLab > Settings > CI/CD > Variables** (not in the repository):

`POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `YANDEX_API_KEY`, `YANDEX_FOLDER_ID`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_HOST`, `MAIL_PORT`, `CORS_EXTRA_ORIGINS`

### VPS requirements

- Docker + Docker Compose
- Java 21 (for running tests)
- Node.js 22 + Yarn (for frontend TypeScript checks)
- GitLab Runner (shell executor), user `gitlab-runner` added to `docker` group

Setup script: `scripts/setup-runner.sh`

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
├── scripts/
│   ├── setup-runner.sh           # VPS setup script
│   └── deploy-manual.sh          # Manual deploy script
├── compose.yml                   # Local development
├── compose.dev.yml               # Dev environment (VPS)
├── compose.prod.yml              # Production environment (VPS)
├── .gitlab-ci.yml                # CI/CD pipeline
├── .example.env                  # Environment variables template
└── README.md
```

---

## 👥 Team

- **Arseniy Kalentyev** — frontend development
- **Alexey Krasnov** — backend development
- **Anastasia Krasnova** — UI/UX design ([Behance](https://www.behance.net/96d27362))

---

## 📌 Notes

- RESTful API
- Multilingual UI (7 languages)
- Redis is used for storing live user learning sessions
- Fully containerized with Docker
- Testcontainers for integration tests (PostgreSQL, Redis)
