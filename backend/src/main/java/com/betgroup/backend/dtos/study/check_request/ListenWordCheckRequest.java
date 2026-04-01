package com.betgroup.backend.dtos.study.check_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Запрос на проверку введённого слова в упражнении на аудирование.
 */
@Data
@Schema(description = "Запрос на проверку введённого слова в упражнении на аудирование")
public class ListenWordCheckRequest {

    @Schema(description = "Текст, введённый пользователем")
    private String text;

    @Schema(description = "Идентификатор аудиофайла")
    private String audioId;
}
