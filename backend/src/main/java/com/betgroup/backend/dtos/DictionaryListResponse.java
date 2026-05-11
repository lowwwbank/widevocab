package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Ответ со списком словарных записей пользователя.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Ответ со списком словарных записей пользователя")
public class DictionaryListResponse {

    @Schema(description = "Общее количество записей в словаре")
    private long total;

    @Schema(description = "Список словарных записей")
    private List<DictionaryEntry> dictionary;

    /**
     * Одна запись словаря, содержащая слово на родном и изучаемом языках.
     */
    @Data
    @Schema(description = "Запись словаря")
    public static class DictionaryEntry {

        @Schema(description = "Идентификатор слова в словаре пользователя")
        private Long wordId;

        @Schema(description = "Слово на родном языке")
        private String langFrom;

        @Schema(description = "Слово на изучаемом языке")
        private String langTo;

        @Schema(description = "Статус изучения слова (new/learned/learning)")
        private String status;

        @Schema(description = "Идентификатор аудиозаписи произношения")
        private Long audioId;

        @Schema(description = "Список примеров использования слова с идентификаторами")
        private List<WordExamplesDto.Example> examples;
    }
}
