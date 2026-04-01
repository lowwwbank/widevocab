package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Ответ с данными для главного экрана обучения.
 */
@Data
@Schema(description = "Ответ с данными для главного экрана обучения")
public class MainScreenResponse {

    @Schema(description = "Тип экрана (всегда 'main')")
    private String screenType;

    /**
     * Создаёт ответ для главного экрана.
     */
    public MainScreenResponse() {
        this.screenType = "main";
    }
}
