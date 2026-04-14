#!/bin/bash
# =============================================================================
# Ручной деплой (если нужно развернуть без GitLab CI)
# =============================================================================
#
# Использование:
#   ./scripts/deploy-manual.sh dev    — деплой dev-стенда
#   ./scripts/deploy-manual.sh prod   — деплой prod-стенда
#
# Перед запуском убедись, что переменные окружения заданы:
#   export POSTGRES_DB=widevocab
#   export POSTGRES_USER=widevocab
#   export POSTGRES_PASSWORD=<пароль>
#   export YANDEX_API_KEY=<ключ>
#   export YANDEX_FOLDER_ID=<folder_id>
#   export MAIL_USERNAME=<email>
#   export MAIL_PASSWORD=<пароль>
#
# Или создай файл .env и загрузи: source .env
# =============================================================================

set -e

ENV=${1:-dev}

if [ "$ENV" != "dev" ] && [ "$ENV" != "prod" ]; then
    echo "Использование: $0 [dev|prod]"
    exit 1
fi

if [ "$ENV" = "dev" ]; then
    PROJECT="widevocab-dev"
    COMPOSE_FILE="compose.dev.yml"
else
    PROJECT="widevocab-prod"
    COMPOSE_FILE="compose.prod.yml"
fi

echo "=== Деплой $ENV-стенда ==="
echo "Compose file: $COMPOSE_FILE"
echo "Project name: $PROJECT"
echo ""

# Проверяем обязательные переменные
REQUIRED_VARS="POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD YANDEX_API_KEY YANDEX_FOLDER_ID"
MISSING=""
for VAR in $REQUIRED_VARS; do
    if [ -z "${!VAR}" ]; then
        MISSING="$MISSING $VAR"
    fi
done

if [ -n "$MISSING" ]; then
    echo "ОШИБКА: Не заданы переменные:$MISSING"
    echo "Задай их через export или source .env"
    exit 1
fi

echo "=== Остановка старых контейнеров ==="
docker compose -p "$PROJECT" -f "$COMPOSE_FILE" down --remove-orphans || true

echo "=== Сборка и запуск ==="
docker compose -p "$PROJECT" -f "$COMPOSE_FILE" up -d --build

echo ""
echo "=== Готово! ==="
docker compose -p "$PROJECT" -f "$COMPOSE_FILE" ps
