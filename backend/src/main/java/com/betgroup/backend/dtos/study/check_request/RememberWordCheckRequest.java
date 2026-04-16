package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Запрос на проверку запомненного слова.
 */
@Data
@Schema(description = "Запрос на проверку запомненного слова")
public class RememberWordCheckRequest {

    @NotNull
    @Schema(description = "Идентификатор записи слова в словаре пользователя")
    private Long wordId;
}
