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

2. Create a .env file in the project root based on the following template:

````
POSTGRES_DB=
POSTGRES_USER=
POSTGRES_PASSWORD=

YANDEX_API_KEY=
YANDEX_FOLDER_ID=
````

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