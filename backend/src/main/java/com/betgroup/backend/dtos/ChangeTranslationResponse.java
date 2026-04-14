package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Ответ на запрос изменения перевода слова.
 */
@Data
@Schema(description = "Ответ на запрос изменения перевода слова")
public class ChangeTranslationResponse {

    @Schema(description = "Признак успешного выполнения операции")
    private boolean success;

    @Schema(description = "Слово с обновлённым переводом")
    private Word word;

    /**
     * Вложенный объект, содержащий слово и его перевод.
     */
    @Data
    @AllArgsConstructor
    @Schema(description = "Слово и его перевод")
    public static class Word {

        @Schema(description = "Слово на изучаемом языке")
        private String word;

        @Schema(description = "Перевод слова")
        private String translation;
    }
}
