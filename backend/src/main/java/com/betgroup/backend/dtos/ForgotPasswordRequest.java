package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на восстановление пароля по электронной почте.
 */
@Data
@Schema(description = "Запрос на восстановление пароля")
public class ForgotPasswordRequest {

    @Schema(description = "Электронная почта пользователя")
    private String email;

    @Schema(description = "Язык для отправки письма с кодом восстановления")
    private String language;
}
