package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на проверку составленной пары слово-перевод.
 */
@Data
@Schema(description = "Запрос на проверку составленной пары слово-перевод")
public class MakePairsCheckRequest {

    @Schema(description = "Слово на изучаемом языке")
    private String word;

    @Schema(description = "Перевод, выбранный пользователем")
    private String translation;
}
