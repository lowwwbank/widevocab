package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

/**
 * Ответ на запрос поиска слов в словаре.
 */
@Data
@Schema(description = "Ответ на запрос поиска слов")
public class WordsSearchResponse {

    @Schema(description = "Список найденных слов с переводами")
    private List<WordSuggestion> listWords;

    @Schema(description = "Исправленный текст запроса, заполняется если пользователь ошибся в слове")
    private String correctedQuery;

    /**
     * Предложенное слово с переводом и текущим статусом изучения.
     */
    @Data
    @Schema(description = "Предложенное слово с переводом и статусом изучения")
    public static class WordSuggestion {

        @Schema(description = "Идентификатор слова в словаре, null если отсутствует")
        private Long id;

        @Schema(description = "Слово на изучаемом языке")
        private String word;

        @Schema(description = "Перевод слова")
        private String translation;

        @Schema(description = "Текущее состояние изучения слова")
        private WordState state;
    }
}
