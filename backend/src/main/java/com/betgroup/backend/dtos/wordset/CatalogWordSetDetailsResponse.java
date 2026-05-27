package com.betgroup.backend.dtos.wordset;

import com.betgroup.backend.entities.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Полные данные набора слов для админской карточки/редактирования.
 * Возвращается по эндпоинту {@code GET /api/catalog/word-sets/{id}} без фильтрации по
 * языковой паре пользователя, с полным списком слов набора.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Полные данные набора слов для админской карточки/редактирования")
public class CatalogWordSetDetailsResponse {

    @Schema(description = "Идентификатор набора", example = "42")
    private Long id;

    @Schema(description = "Название набора", example = "Basic English 100")
    private String name;

    @Schema(description = "Краткое описание для карточки в каталоге")
    private String shortDescription;

    @Schema(description = "Полное описание для страницы набора")
    private String fullDescription;

    @Schema(description = "Код изучаемого языка (immutable после создания)", example = "en")
    private String studyLanguage;

    @Schema(description = "Код нативного языка (immutable после создания)", example = "ru")
    private String nativeLanguage;

    @Schema(description = "Уровень сложности", allowableValues = {"BEGINNER", "INTERMEDIATE", "ADVANCED"})
    private String difficulty;

    @Schema(description = "Категория", example = "travel")
    private Category category;

    @Schema(description = "URL обложки (опционально)")
    private String imageUrl;

    @Schema(description = "Количество слов в наборе", example = "100")
    private Integer wordCount;

    @Schema(description = "Количество пользователей, добавивших набор", example = "27")
    private Long usersCount;

    @Schema(description = "Идентификатор автора набора; {@code null} для глобальных наборов", example = "1")
    private Long ownerId;

    @Schema(description = "Время создания набора")
    private Instant createdAt;

    @Schema(description = "Слова набора в порядке добавления")
    private List<WordItemResponse> words;

    /**
     * Слово из набора с позицией в списке.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(description = "Слово из набора")
    public static class WordItemResponse {

        @Schema(description = "Слово на изучаемом языке", example = "apple")
        private String studyLangWord;

        @Schema(description = "Перевод на нативный язык", example = "яблоко")
        private String userLangWord;

        @Schema(description = "Порядок слова в наборе (0-based)", example = "0")
        private Integer position;
    }
}
