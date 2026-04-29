package com.betgroup.backend.dtos.wordset;

import com.betgroup.backend.entities.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Ответ со списком всех наборов для админского каталога.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Админский список наборов слов")
public class CatalogWordSetListResponse {

    @Schema(description = "Список наборов")
    private List<CatalogWordSetSummary> sets;

    @Schema(description = "Метаданные пагинации")
    private PaginationInfo pagination;

    /**
     * Краткая информация о наборе для админского списка.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(description = "Краткая информация о наборе слов (админский вид)")
    public static class CatalogWordSetSummary {

        @Schema(description = "Идентификатор набора", example = "1")
        private Long id;

        @Schema(description = "Название набора")
        private String name;

        @Schema(description = "Краткое описание для карточки", nullable = true)
        private String shortDescription;

        @Schema(description = "Код изучаемого языка", example = "en")
        private String studyLanguage;

        @Schema(description = "Код нативного языка", example = "ru")
        private String nativeLanguage;

        @Schema(description = "Сложность", example = "BEGINNER")
        private String difficulty;

        @Schema(description = "Категория", example = "general")
        private Category category;

        @Schema(description = "Количество слов", example = "100")
        private int wordCount;

        @Schema(description = "URL обложки")
        private String imageUrl;

        @Schema(description = "Идентификатор владельца (null — глобальный набор)", nullable = true)
        private Long ownerId;

        @Schema(description = "Количество пользователей, добавивших набор", example = "12")
        private long usersCount;

        @Schema(description = "Время создания")
        private Instant createdAt;
    }
}
