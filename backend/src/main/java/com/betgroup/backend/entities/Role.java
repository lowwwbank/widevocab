package com.betgroup.backend.entities;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Роль пользователя в системе.
 * Определяет уровень доступа к защищённым эндпоинтам.
 */
@Schema(description = "Роль пользователя")
public enum Role {

    /** Обычный пользователь. */
    @Schema(description = "Обычный пользователь")
    USER,

    /** Администратор с доступом к каталогу наборов слов. */
    @Schema(description = "Администратор")
    ADMIN
}
