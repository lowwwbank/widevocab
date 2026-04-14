package com.betgroup.backend.config;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Базовый класс для интеграционных тестов с полным Spring-контекстом.
 * Используется для тестов сервисов, контроллеров и сквозных сценариев.
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class BaseIntegrationTest extends TestContainers {
}
