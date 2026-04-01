package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на добавление перевода к слову.
 */
@Data
@Schema(description = "Запрос на добавление перевода к слову")
public class AddTranslationRequest {

    @Schema(description = "Текст перевода")
    private String translation;
}
