package com.betgroup.backend.dtos.yandex;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ Yandex Dictionary API на запрос lookup.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Ответ Yandex Dictionary API")
public class YandexDictionaryResponse {

    @Schema(description = "Словарные статьи (по одной на часть речи / омоним)")
    private List<Definition> def;

    /**
     * Словарная статья.
     */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(description = "Словарная статья")
    public static class Definition {

        @Schema(description = "Исходное слово")
        private String text;

        @Schema(description = "Часть речи")
        private String pos;

        @Schema(description = "Транскрипция")
        private String ts;

        @Schema(description = "Варианты перевода")
        private List<Translation> tr;
    }

    /**
     * Вариант перевода.
     */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(description = "Вариант перевода")
    public static class Translation {

        @Schema(description = "Текст перевода")
        private String text;

        @Schema(description = "Часть речи перевода")
        private String pos;
    }
}
