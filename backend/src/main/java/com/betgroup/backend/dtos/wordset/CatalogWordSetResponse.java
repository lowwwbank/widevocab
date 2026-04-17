package com.betgroup.backend.dtos.wordset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Ответ админских операций создания/обновления набора.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Результат админской операции над набором слов")
public class CatalogWordSetResponse {

    @Schema(description = "Идентификатор набора", example = "1")
    private Long id;

    @Schema(description = "Название набора")
    private String name;

    @Schema(description = "Код изучаемого языка", example = "en")
    private String studyLanguage;

    @Schema(description = "Код нативного языка", example = "ru")
    private String nativeLanguage;

    @Schema(description = "Количество слов в наборе", example = "100")
    private int wordCount;

    @Schema(description = "Время создания")
    private Instant createdAt;
}
