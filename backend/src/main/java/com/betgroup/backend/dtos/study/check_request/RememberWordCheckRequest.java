package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на проверку запомненного слова.
 */
@Data
@Schema(description = "Запрос на проверку запомненного слова")
public class RememberWordCheckRequest {

    @Schema(description = "Слово, которое пользователь запомнил")
    private String word;
}
