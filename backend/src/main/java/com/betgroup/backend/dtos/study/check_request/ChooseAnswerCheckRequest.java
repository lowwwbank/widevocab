package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на проверку выбранного ответа в упражнении на выбор.
 */
@Data
@Schema(description = "Запрос на проверку выбранного ответа в упражнении на выбор")
public class ChooseAnswerCheckRequest {

    @Schema(description = "Слово, для которого выбран ответ")
    private String word;

    @Schema(description = "Выбранный пользователем вариант ответа")
    private String selectedOptions;
}
