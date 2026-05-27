package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на смену изучаемого языка.
 */
@Data
@Schema(description = "Запрос на смену изучаемого языка")
public class StudyLanguageRequest {

    @Schema(description = "Код изучаемого языка (en, ru, es, de, fr, it)", example = "es")
    private String studyLanguage;
}
