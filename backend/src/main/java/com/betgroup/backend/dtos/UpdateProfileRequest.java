package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на обновление профиля пользователя.
 */
@Data
@Schema(description = "Запрос на обновление профиля пользователя")
public class UpdateProfileRequest {

    @Schema(description = "Новое имя пользователя")
    private String name;

    @Schema(description = "Новая электронная почта пользователя")
    private String email;

    @Schema(description = "Новый пароль пользователя")
    private String password;

    @Schema(description = "Код выбранного языка для изучения")
    private String selectLang;
}
