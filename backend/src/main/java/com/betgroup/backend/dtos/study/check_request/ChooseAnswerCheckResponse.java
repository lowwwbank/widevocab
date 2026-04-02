package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ответ с результатом проверки выбранного варианта.
 * Содержит флаг успешности и правильный ответ.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Ответ с результатом проверки выбранного варианта")
public class ChooseAnswerCheckResponse {

    @Schema(description = "Признак правильности выбранного ответа")
    private boolean success;

    @Schema(description = "Правильный ответ")
    private String correctAnswer;
}
