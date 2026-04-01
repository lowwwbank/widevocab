package com.betgroup.backend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ответ API с признаком успеха и необязательным текстовым сообщением.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Ответ API с признаком успеха и необязательным сообщением")
public class SuccessApiResponse {

    @Schema(description = "Признак успешного выполнения операции")
    private boolean success;

    @Schema(description = "Дополнительное текстовое сообщение")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String message;

    /**
     * Создаёт ответ только с признаком успеха, без сообщения.
     *
     * @param success признак успеха
     */
    public SuccessApiResponse(boolean success) {
        this.success = success;
    }
}
