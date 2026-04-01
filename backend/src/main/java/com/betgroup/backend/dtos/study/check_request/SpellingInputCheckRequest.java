package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на проверку ввода буквы в упражнении на правописание.
 */
@Data
@Schema(description = "Запрос на проверку ввода буквы в упражнении на правописание")
public class SpellingInputCheckRequest {

    @Schema(description = "Слово на родном языке")
    private String word;

    @Schema(description = "Текущий введённый текст")
    private String currentInput;

    @Schema(description = "Следующая введённая буква")
    private String nextLetter;
}
