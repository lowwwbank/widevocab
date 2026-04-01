package com.betgroup.backend.dtos.study.help_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на получение подсказки в упражнении на аудирование.
 */
@Data
@Schema(description = "Запрос на получение подсказки в упражнении на аудирование")
public class ListenWordHelpRequest {

    @Schema(description = "Идентификатор аудиофайла, для которого запрашивается подсказка")
    private String audioId;
}
