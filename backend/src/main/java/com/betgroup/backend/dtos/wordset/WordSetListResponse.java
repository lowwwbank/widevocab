package com.betgroup.backend.dtos.wordset;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.betgroup.backend.entities.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Ответ со списком доступных наборов слов для пользователя.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Список доступных наборов слов")
public class WordSetListResponse {

    @Schema(description = "Список наборов")
    private List<WordSetSummary> sets;

    @Schema(description = "Метаданные пагинации")
    private PaginationInfo pagination;

    /**
     * Краткая информация о наборе для каталога пользователя.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(description = "Краткая информация о наборе слов для каталога")
    public static class WordSetSummary {

        @Schema(description = "Идентификатор набора", example = "1")
        private Long id;

        @Schema(description = "Название набора")
        private String name;

        @Schema(description = "Краткое описание")
        private String shortDescription;

        @Schema(description = "Сложность", example = "BEGINNER")
        private String difficulty;

        @Schema(description = "Категория", example = "general")
        private Category category;

        @Schema(description = "Количество слов", example = "100")
        private int wordCount;

        @Schema(description = "URL обложки")
        private String imageUrl;

        @Schema(description = "Добавлен ли набор в словарь текущего пользователя")
        @JsonProperty("isAdded")
        private boolean isAdded;
    }
}
