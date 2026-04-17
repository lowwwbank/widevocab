package com.betgroup.backend.dtos.wordset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Результат удаления набора из словаря пользователя.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Результат удаления набора из словаря")
public class WordSetRemoveResponse {

    @Schema(description = "Признак успеха операции")
    private boolean ok;

    @Schema(description = "Сколько слов удалено из словаря", example = "95")
    private int removedCount;
}
