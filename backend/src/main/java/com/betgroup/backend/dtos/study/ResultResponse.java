package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Ответ с данными для экрана результатов обучения.
 * Содержит мотивационную фразу по итогам сессии.
 */
@Data
@Schema(description = "Ответ с данными для экрана результатов обучения")
public class ResultResponse {

    @Schema(description = "Тип экрана (всегда 'result')")
    private String screenType;

    @Schema(description = "Мотивационная фраза по итогам обучения")
    private String motivationalPhrase;

    /**
     * Создаёт ответ для экрана результатов.
     *
     * @param motivationalPhrase мотивационная фраза
     */
    public ResultResponse(String motivationalPhrase) {
        this.screenType = "result";
        this.motivationalPhrase = motivationalPhrase;
    }
}
