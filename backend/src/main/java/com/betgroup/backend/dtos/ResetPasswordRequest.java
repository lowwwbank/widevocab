package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на сброс пароля с использованием кода подтверждения.
 */
@Data
@Schema(description = "Запрос на сброс пароля")
public class ResetPasswordRequest {

    @Schema(description = "Электронная почта пользователя")
    private String email;

    @Schema(description = "Код подтверждения, отправленный на почту")
    private String code;

    @Schema(description = "Новый пароль пользователя")
    private String newPassword;

    @Schema(description = "Язык интерфейса пользователя")
    private String language;
}
