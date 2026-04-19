package com.betgroup.backend.dtos.wordset;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.betgroup.backend.entities.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Детальная информация о наборе слов с полным списком слов.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Детальная информация о наборе с полным списком слов")
public class WordSetDetailsResponse {

    @Schema(description = "Идентификатор набора", example = "1")
    private Long id;

    @Schema(description = "Название набора")
    private String name;

    @Schema(description = "Краткое описание")
    private String shortDescription;

    @Schema(description = "Полное описание")
    private String fullDescription;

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

    @Schema(description = "Список слов набора с переводами")
    private List<WordSetItemDto> words;

    /**
     * Слово из набора с признаком наличия в словаре пользователя.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(description = "Слово из набора")
    public static class WordSetItemDto {

        @Schema(description = "Слово на изучаемом языке", example = "life")
        private String studyLangWord;

        @Schema(description = "Перевод на нативный язык", example = "жизнь")
        private String userLangWord;

        @Schema(description = "Есть ли слово уже в словаре пользователя (любым путём)")
        @JsonProperty("isInDictionary")
        private boolean isInDictionary;
    }
}
