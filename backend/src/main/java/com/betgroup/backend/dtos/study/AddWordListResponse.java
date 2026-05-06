package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * Ответ с очередной порцией слов для экрана добавления слов.
 */
@Data
@AllArgsConstructor
@Schema(description = "Ответ с очередной порцией слов для экрана добавления слов")
public class AddWordListResponse {

    @Schema(description = "Список слов для добавления")
    private List<WordDto> words;

    @Schema(description = "Есть ли ещё доступные слова после текущей порции")
    private boolean hasMoreWords;
}
