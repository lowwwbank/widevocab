package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на изменение состояния изучения слова и его перевода.
 */
@Data
@Schema(description = "Запрос на изменение состояния изучения слова")
public class WordStateChange {

    @Schema(description = "Новое состояние изучения слова")
    private WordState state;

    @Schema(description = "Перевод слова")
    private String translation;
}
