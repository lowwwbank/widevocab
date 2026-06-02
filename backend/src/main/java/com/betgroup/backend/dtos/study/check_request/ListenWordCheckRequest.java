package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Запрос на проверку введённого слова в упражнении на аудирование.
 */
@Data
@Schema(description = "Запрос на проверку введённого слова в упражнении на аудирование")
public class ListenWordCheckRequest {

    @NotNull
    @Schema(description = "Идентификатор записи слова в словаре пользователя")
    private Long wordId;

    @Schema(description = "Текст, введённый пользователем")
    private String text;

    @Min(0)
    @Schema(description = "Число неверных попыток до отправки (0, если ошибок не было)")
    private int mistakeCount;
}
