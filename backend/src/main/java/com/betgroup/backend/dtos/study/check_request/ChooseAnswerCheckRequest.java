package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Запрос на проверку выбранного ответа в упражнении на выбор.
 */
@Data
@Schema(description = "Запрос на проверку выбранного ответа в упражнении на выбор")
public class ChooseAnswerCheckRequest {

    @NotNull
    @Schema(description = "Идентификатор записи слова в словаре пользователя")
    private Long wordId;

    @Schema(description = "Выбранный пользователем вариант ответа")
    private String selectedOptions;

    @Min(0)
    @Schema(description = "Число неверных попыток до отправки (0, если ошибок не было)")
    private int mistakeCount;
}
