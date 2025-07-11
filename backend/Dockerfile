# Используем официальный образ Java с Maven для сборки
FROM maven:3.9.6-eclipse-temurin-21 AS builder

# Устанавливаем рабочую директорию
WORKDIR /app

# Копируем проект в контейнер
COPY ./ ./

# Собираем jar-файл (Maven wrapper можно использовать тоже)
RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -DskipTests

# --- Вторая стадия: минимальный образ для запуска ---
FROM eclipse-temurin:21-jre

WORKDIR /app

# Копируем jar из предыдущей стадии
COPY --from=builder /app/target/*.jar app.jar

# Указываем команду запуска приложения
ENTRYPOINT ["java", "-jar", "app.jar"]
