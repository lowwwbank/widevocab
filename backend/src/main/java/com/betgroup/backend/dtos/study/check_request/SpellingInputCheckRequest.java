package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Запрос на проверку ввода буквы в упражнении на правописание.
 */
@Data
@Schema(description = "Запрос на проверку ввода буквы в упражнении на правописание")
public class SpellingInputCheckRequest {

    @NotNull
    @Schema(description = "Идентификатор записи слова в словаре пользователя")
    private Long wordId;

    @Schema(description = "Текущий введённый текст")
    private String currentInput;

    @Schema(description = "Следующая введённая буква")
    private String nextLetter;
}
