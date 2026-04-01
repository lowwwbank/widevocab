package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на проверку кода подтверждения, отправленного на почту.
 */
@Data
@Schema(description = "Запрос на проверку кода подтверждения")
public class VerifyCodeRequest {

    @Schema(description = "Электронная почта пользователя")
    private String email;

    @Schema(description = "Код подтверждения")
    private String code;

    @Schema(description = "Язык интерфейса пользователя")
    private String language;
}
