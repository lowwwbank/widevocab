package com.betgroup.backend.dtos.wordset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Результат перевода слова при создании набора.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Результат перевода слова при создании набора")
public class WordSetTranslateResponse {

    @Schema(description = "Переведённое слово", example = "огонь")
    private String translatedText;

    @Schema(
            description = "Исправленный исходный текст",
            example = "receive",
            nullable = true
    )
    private String correctedSource;
}
