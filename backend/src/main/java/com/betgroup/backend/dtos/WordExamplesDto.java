package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * DTO с примерами использования слова.
 */
@Data
@Schema(description = "Примеры использования слова")
public class WordExamplesDto {

    @Schema(description = "Список примеров использования слова")
    private List<Example> examples;

    /**
     * Один пример использования слова с переводом.
     */
    @Data
    @Schema(description = "Пример использования слова")
    public static class Example {

        @Schema(description = "Идентификатор примера")
        private String id;

        @Schema(description = "Текст примера на изучаемом языке")
        private String text;

        @Schema(description = "Перевод примера на родной язык")
        private String translation;
    }
}
