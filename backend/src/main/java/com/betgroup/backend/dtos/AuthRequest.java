package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на аутентификацию или регистрацию пользователя.
 */
@Data
@Schema(description = "Запрос на аутентификацию или регистрацию пользователя")
public class AuthRequest {

    @Schema(description = "Логин пользователя")
    private String login;

    @Schema(description = "Электронная почта пользователя")
    private String email;

    @Schema(description = "Пароль пользователя")
    private String password;

    @Schema(description = "Язык интерфейса пользователя")
    private String language;
}
