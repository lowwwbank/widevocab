package com.betgroup.backend;

import com.betgroup.backend.config.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Проверяет успешную загрузку Spring-контекста приложения.
 */
@DisplayName("BackendApplication: загрузка контекста")
class BackendApplicationTests extends BaseIntegrationTest {

    /**
     * Проверяет, что контекст приложения поднимается без ошибок.
     */
    @Test
    @DisplayName("Контекст приложения загружается успешно")
    void contextLoads() {
    }
}
