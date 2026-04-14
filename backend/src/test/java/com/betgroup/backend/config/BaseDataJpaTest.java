package com.betgroup.backend.config;

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Базовый класс для slice-тестов JPA-репозиториев.
 * Поднимает только JPA-слой, без полного Spring-контекста.
 */
@DataJpaTest
@ActiveProfiles("test")
public abstract class BaseDataJpaTest extends TestContainers {
}
