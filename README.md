# 📚 WideVocab — Vocabulary Learning Web App

**WideVocab** is a language learning web service that helps users memorize and retain vocabulary through spaced repetition techniques and interactive exercises.

---

## 🚀 Features

- User registration and authentication
- Profile management
- Personal Dictionary
- Word translations, usage examples, and pronunciation audio
- Spaced repetition–based learning and review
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

## ⚙️ Getting Started

1. Clone the repository:

```bash
git clone https://gitlab.com/your-team/widevocab.git
cd widevocab
```

2. Create a `.env` file in the project root based on `.example.env`:

```bash
cp .example.env .env
```

Then fill in the required values:

````
# Docker Compose env file references
backend_env=.env
db_env=.env
pgadmin_env=.env

# PostgreSQL
POSTGRES_DB=postgres
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_password

# Database connection (used by Spring Boot)
DB_HOST=db
DB_PORT=5432

# Yandex Cloud API
YANDEX_API_KEY=
YANDEX_FOLDER_ID=

# PgAdmin
PGADMIN_DEFAULT_PASSWORD=

# Mail (SMTP) - required for email verification and password reset
MAIL_USERNAME=your_email@example.com
MAIL_PASSWORD=your_app_password
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
````

#### Environment Variables Reference

| Variable | Required | Description |
|---|---|---|
| `POSTGRES_DB` | Yes | Database name |
| `POSTGRES_USER` | Yes | Database user |
| `POSTGRES_PASSWORD` | Yes | Database password |
| `DB_HOST` | No | Database host (default: `db` for Docker) |
| `DB_PORT` | No | Database port (default: `5432`) |
| `YANDEX_API_KEY` | Yes | Yandex Cloud API key for translations and TTS |
| `YANDEX_FOLDER_ID` | Yes | Yandex Cloud folder ID |
| `MAIL_USERNAME` | Yes | SMTP email address for sending verification codes |
| `MAIL_PASSWORD` | Yes | SMTP app password |
| `MAIL_HOST` | No | SMTP host (default: `smtp.gmail.com`) |
| `MAIL_PORT` | No | SMTP port (default: `587`) |
| `backend_env` / `db_env` / `pgadmin_env` | Yes | Path to env file for Docker Compose services (set to `.env`) |

#### Where to get YANDEX_API_KEY and YANDEX_FOLDER_ID
To use Yandex Cloud Translate API for word translations and pronunciation audio:

- Go to https://cloud.yandex.com

- Create an account (if not already)

- Create a folder in your cloud dashboard

- Enable the Translate API

- Generate an API key in the "API Keys" section

- Use that API key as YANDEX_API_KEY

- Copy your folder ID from the folder settings and use it as YANDEX_FOLDER_ID

**Note**: The PostgreSQL and Redis credentials are used for internal containers only and can be customized freely.

3. Launch the project:

````
docker-compose up --build
````

Frontend will be available at: http://localhost:8081

## 👥 Team

- **Arseniy Kalentyev** — frontend development

- **Alexey Krasnov** — backend development

- **Anastasia Krasnova** — UI/UX design ([Behance](https://www.behance.net/96d27362))

## 📌 Notes

- RESTful API

- Multilingual UI

- Redis is used for storing live user learning sessions

- Fully containerized with Docker