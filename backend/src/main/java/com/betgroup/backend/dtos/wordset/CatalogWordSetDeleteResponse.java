package com.betgroup.backend.dtos.wordset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ответ на удаление набора из каталога.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Результат удаления набора из каталога")
public class CatalogWordSetDeleteResponse {

    @Schema(description = "Признак успешности операции")
    private boolean ok;

    @Schema(description = "Количество пользователей, у которых был добавлен этот набор",
            example = "12")
    private int affectedUsers;
}
