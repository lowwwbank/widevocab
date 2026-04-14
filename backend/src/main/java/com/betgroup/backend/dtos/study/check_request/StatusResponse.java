package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Универсальный ответ со статусом выполнения операции.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Универсальный ответ со статусом выполнения операции")
public class StatusResponse {

    @Schema(description = "Статус выполнения операции (true — успех, false — неудача)")
    private boolean status;
}
