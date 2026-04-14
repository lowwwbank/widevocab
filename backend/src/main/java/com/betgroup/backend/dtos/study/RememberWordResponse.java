package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ с данными для экрана запоминания слов.
 * Содержит список слов для повторения.
 */
@Data
@Schema(description = "Ответ с данными для экрана запоминания слов")
public class RememberWordResponse {

    @Schema(description = "Тип экрана (всегда 'remember_word')")
    private String screenType;

    @Schema(description = "Список слов для запоминания")
    private List<WordDto> words;

    /**
     * Создаёт ответ для экрана запоминания слов.
     *
     * @param words список слов для запоминания
     */
    public RememberWordResponse(List<WordDto> words) {
        this.screenType = "remember_word";
        this.words = words;
    }
}
