package com.betgroup.backend.dtos.yandex;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Описание одной ошибки в исходном тексте по версии Yandex Speller.
 * Содержит позицию ошибки, длину фрагмента, исходное слово и предложенные варианты замены.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Описание одной ошибки от Yandex Speller")
public class YandexSpellerCorrection {

    @Schema(description = "Код ошибки (1=неизвестное слово, 2=повтор, 3=регистр)")
    private Integer code;

    @Schema(description = "Позиция первого символа ошибки в исходном тексте")
    private Integer pos;

    @Schema(description = "Длина ошибочного фрагмента")
    private Integer len;

    @Schema(description = "Исходное слово с ошибкой")
    private String word;

    @Schema(description = "Варианты замены, упорядоченные по релевантности")
    private List<String> s;
}
