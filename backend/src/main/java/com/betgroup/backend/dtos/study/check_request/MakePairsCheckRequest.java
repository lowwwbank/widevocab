package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Запрос на проверку составленной пары слово-перевод.
 */
@Data
@Schema(description = "Запрос на проверку составленной пары слово-перевод")
public class MakePairsCheckRequest {

    @NotNull
    @Schema(description = "Идентификатор записи слова в словаре пользователя")
    private Long wordId;

    @Schema(description = "Перевод, выбранный пользователем")
    private String translation;

    @Min(0)
    @Schema(description = "Число неверных попыток до отправки (0, если ошибок не было)")
    private int mistakeCount;
}
