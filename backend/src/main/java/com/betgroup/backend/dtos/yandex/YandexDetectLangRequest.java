package com.betgroup.backend.dtos.yandex;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Запрос на определение языка текста через Yandex Translate API.
 */
@Data
@Schema(description = "Запрос на определение языка текста через Yandex Translate API")
public class YandexDetectLangRequest {

    @Schema(description = "Идентификатор каталога в Yandex Cloud")
    private String folderId;

    @Schema(description = "Текст, язык которого нужно определить")
    private String text;

    @Schema(description = "Список подсказок по возможным языкам")
    private List<String> languageCodeHints;
}
