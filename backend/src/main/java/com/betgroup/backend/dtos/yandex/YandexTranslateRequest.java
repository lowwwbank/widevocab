package com.betgroup.backend.dtos.yandex;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Запрос на перевод текстов через Yandex Translate API.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Запрос на перевод текстов через Yandex Translate API")
public class YandexTranslateRequest {

    @Schema(description = "Идентификатор каталога в Yandex Cloud")
    private String folderId;

    @Schema(description = "Код исходного языка")
    private String sourceLanguageCode;

    @Schema(description = "Код целевого языка перевода")
    private String targetLanguageCode;

    @Schema(description = "Список текстов для перевода")
    private List<String> texts;

    @Schema(description = "Включить автоматическую коррекцию опечаток в исходном тексте")
    private Boolean speller;
}
