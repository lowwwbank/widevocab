package com.betgroup.backend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Стандартный ответ API с признаком успеха и необязательным сообщением об ошибке.
 */
@Data
@AllArgsConstructor
@Schema(description = "Стандартный ответ API с признаком успеха и необязательным сообщением об ошибке")
public class OkApiResponse {

    @Schema(description = "Признак успешного выполнения запроса")
    private boolean ok;

    @Schema(description = "Сообщение об ошибке (присутствует только при неуспешном запросе)")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String errorMessage;

    /**
     * Создаёт ответ с ошибкой и указанным сообщением.
     *
     * @param errorMessage сообщение об ошибке
     */
    public OkApiResponse(String errorMessage) {
        this.ok = false;
        this.errorMessage = errorMessage;
    }

    /**
     * Создаёт успешный ответ без сообщения об ошибке.
     */
    public OkApiResponse() {
        this.ok = true;
    }
}
