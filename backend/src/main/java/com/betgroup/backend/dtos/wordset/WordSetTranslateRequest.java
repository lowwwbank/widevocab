package com.betgroup.backend.dtos.wordset;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Запрос на перевод одного слова при создании набора слов.
 * Создатель набора заполняет одно из двух полей пары — изучаемое или нативное слово,
 * сервис возвращает противоположный вариант.
 */
@Data
@Schema(description = "Запрос на перевод слова при создании набора")
public class WordSetTranslateRequest {

    @Schema(description = "Слово для перевода", example = "fire")
    @NotBlank
    private String text;

    @Schema(description = "Код исходного языка слова", example = "en")
    @NotBlank
    private String sourceLanguageCode;

    @Schema(description = "Код целевого языка перевода", example = "ru")
    @NotBlank
    private String targetLanguageCode;
}
