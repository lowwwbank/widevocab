package com.betgroup.backend.dtos.study.help_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ответ с подсказкой для упражнения на аудирование.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Ответ с подсказкой для упражнения на аудирование")
public class ListenWordHelpResponse {

    @Schema(description = "Текст подсказки")
    private String help;
}
