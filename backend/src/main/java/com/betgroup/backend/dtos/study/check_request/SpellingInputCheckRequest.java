package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Запрос на проверку собранного слова в упражнении на правописание.
 * Фронт валидирует позицию каждой буквы локально и шлёт один запрос
 * после набора целого слова. Промахи (неверные тапы) знает только клиент —
 * передаёт их числом в {@code mistakeCount}.
 */
@Data
@Schema(description = "Запрос на проверку собранного слова в упражнении на правописание")
public class SpellingInputCheckRequest {

    @NotNull
    @Schema(description = "Идентификатор записи слова в словаре пользователя")
    private Long wordId;

    @NotBlank
    @Schema(description = "Целое собранное слово на изучаемом языке")
    private String text;

    @Min(0)
    @Schema(description = "Число неверных попыток до отправки (0, если ошибок не было)")
    private int mistakeCount;
}
