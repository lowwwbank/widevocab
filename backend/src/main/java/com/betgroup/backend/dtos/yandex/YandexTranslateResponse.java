package com.betgroup.backend.dtos.yandex;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ с результатами перевода от Yandex Translate API.
 */
@Data
@Schema(description = "Ответ с результатами перевода от Yandex Translate API")
public class YandexTranslateResponse {

    @Schema(description = "Список переводов")
    private List<Translation> translations;

    /**
     * Один результат перевода текста.
     */
    @Data
    @Schema(description = "Результат перевода одного текста")
    public static class Translation {

        @Schema(description = "Переведённый текст")
        private String text;
    }
}
