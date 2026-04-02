package com.betgroup.backend.dtos.yandex;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Ответ с результатом определения языка от Yandex Translate API.
 */
@Data
@Schema(description = "Ответ с результатом определения языка от Yandex Translate API")
public class YandexDetectLangResponse {

    @Schema(description = "Код определённого языка")
    private String languageCode;
}
