package com.betgroup.backend.dtos.wordset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Результат добавления набора в словарь пользователя.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Результат добавления набора в словарь")
public class WordSetAddResponse {

    @Schema(description = "Признак успеха операции")
    private boolean ok;

    @Schema(description = "Сколько слов добавлено в словарь", example = "95")
    private int addedCount;

    @Schema(description = "Сколько слов пропущено (дубликаты)", example = "5")
    private int skippedDuplicates;
}
