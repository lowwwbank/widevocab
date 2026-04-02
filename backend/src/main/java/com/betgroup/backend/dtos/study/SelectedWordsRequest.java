package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Запрос с выбранными пользователем словами для изучения.
 */
@Data
@Schema(description = "Запрос с выбранными пользователем словами для изучения")
public class SelectedWordsRequest {

    @Schema(description = "Список выбранных слов")
    private List<WordDto> selectedWords;
}
