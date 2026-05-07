package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на смену нативного языка пользователя.
 */
@Data
@Schema(description = "Запрос на смену нативного языка пользователя")
public class NativeLanguageRequest {

    @Schema(description = "Код нативного языка (ru, en)", example = "en")
    private String nativeLanguage;
}
