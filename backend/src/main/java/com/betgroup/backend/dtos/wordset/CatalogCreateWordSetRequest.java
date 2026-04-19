package com.betgroup.backend.dtos.wordset;

import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * Запрос на создание нового набора слов (админ).
 * Один запрос создаёт один набор для пары (studyLanguage, nativeLanguage).
 */
@Data
@Schema(description = "Запрос на создание набора слов")
public class CatalogCreateWordSetRequest {

    @Schema(description = "Название набора", example = "Basic 100")
    @NotBlank
    private String name;

    @Schema(description = "Краткое описание")
    @NotBlank
    private String shortDescription;

    @Schema(description = "Полное описание (может быть пустым)")
    private String fullDescription;

    @Schema(description = "Код изучаемого языка", example = "en")
    @NotBlank
    private String studyLanguage;

    @Schema(description = "Код нативного языка", example = "ru")
    @NotBlank
    private String nativeLanguage;

    @Schema(description = "Уровень сложности")
    @NotNull
    private Difficulty difficulty;

    @Schema(description = "Категория (свободная строка)", example = "general")
    @NotBlank
    private Category category;

    @Schema(description = "URL обложки (опционально)")
    private String imageUrl;

    @Schema(description = "Список слов набора")
    @NotEmpty
    @Valid
    private List<WordItemRequest> words;

    /**
     * Слово из набора: пара изучаемый-нативный.
     */
    @Data
    @Schema(description = "Слово в наборе")
    public static class WordItemRequest {

        @Schema(description = "Слово на изучаемом языке", example = "life")
        @NotBlank
        private String studyLangWord;

        @Schema(description = "Перевод на нативный язык", example = "жизнь")
        @NotBlank
        private String userLangWord;
    }
}
