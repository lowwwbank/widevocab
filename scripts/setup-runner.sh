#!/bin/bash
# =============================================================================
# Скрипт установки GitLab Runner на VPS (Ubuntu)
# =============================================================================
#
# Использование:
#   1. Зайди на VPS:  ssh username@<IP>
#   2. Скопируй этот скрипт на сервер
#   3. Запусти:       chmod +x setup-runner.sh && sudo ./setup-runner.sh
#
# После выполнения скрипта нужно зарегистрировать раннер:
#   sudo gitlab-runner register
#   → GitLab instance URL: https://gitlab.com/  (или свой GitLab)
#   → Registration token:  <скопировать из GitLab → Settings → CI/CD → Runners>
#   → Description:         widevocab-runner
#   → Tags:                (оставить пустым, нажать Enter)
#   → Executor:            shell
#
# =============================================================================

set -e

echo "=== 1. Обновление системы ==="
apt-get update && apt-get upgrade -y

echo "=== 2. Установка Docker ==="
if ! command -v docker &> /dev/null; then
    curl -fsSL https://get.docker.com | sh
    systemctl enable docker
    systemctl start docker
    echo "Docker установлен"
else
    echo "Docker уже установлен"
fi

echo "=== 3. Установка Docker Compose ==="
if ! command -v docker compose &> /dev/null; then
    apt-get install -y docker-compose-plugin
    echo "Docker Compose установлен"
else
    echo "Docker Compose уже установлен"
fi

echo "=== 4. Установка Java 21 ==="
if ! java -version 2>&1 | grep -q "21"; then
    apt-get install -y wget apt-transport-https
    wget -O - https://packages.adoptium.net/artifactory/api/gpg/key/public | apt-key add -
    echo "deb https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" \
        > /etc/apt/sources.list.d/adoptium.list
    apt-get update
    apt-get install -y temurin-21-jdk
    echo "Java 21 установлена"
else
    echo "Java 21 уже установлена"
fi

echo "=== 5. Установка GitLab Runner ==="
if ! command -v gitlab-runner &> /dev/null; then
    curl -L "https://packages.gitlab.com/install/repositories/runner/gitlab-runner/script.deb.sh" | bash
    apt-get install -y gitlab-runner
    echo "GitLab Runner установлен"
else
    echo "GitLab Runner уже установлен"
fi

echo "=== 6. Добавление gitlab-runner в группу docker ==="
usermod -aG docker gitlab-runner
echo "Пользователь gitlab-runner добавлен в группу docker"

echo "=== 7. Создание общей docker-сети monitoring-public ==="
# Используется Prometheus (compose.monitoring.yml) для scrape backend'ов dev/prod.
# Аналогично traefik-public — external-сеть, объявляется в docker один раз.
if ! docker network inspect monitoring-public > /dev/null 2>&1; then
    docker network create monitoring-public
    echo "Сеть monitoring-public создана"
else
    echo "Сеть monitoring-public уже существует"
fi

if ! docker network inspect traefik-public > /dev/null 2>&1; then
    docker network create traefik-public
    echo "Сеть traefik-public создана"
else
    echo "Сеть traefik-public уже существует"
fi

echo ""
echo "============================================="
echo "  Установка завершена!"
echo "============================================="
echo ""
echo "Следующий шаг — зарегистрировать раннер:"
echo ""
echo "  sudo gitlab-runner register"
echo ""
echo "Тебе понадобится токен из GitLab:"
echo "  → Твой проект → Settings → CI/CD → Runners → New project runner"
echo ""
echo "При регистрации укажи:"
echo "  URL:       https://gitlab.com/"
echo "  Token:     <из GitLab>"
echo "  Executor:  shell"
echo ""
