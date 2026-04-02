package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ с данными для экрана добавления новых слов.
 * Содержит список слов для изучения и необходимое количество слов.
 */
@Data
@Schema(description = "Ответ с данными для экрана добавления новых слов")
public class AddWordResponse {

    @Schema(description = "Тип экрана (всегда 'add_word')")
    private String screenType;

    @Schema(description = "Список слов для добавления")
    private List<WordDto> words;

    @Schema(description = "Необходимое количество слов для изучения")
    private int requiredWordsCount;

    /**
     * Создаёт ответ для экрана добавления слов.
     *
     * @param words список слов для добавления
     * @param requiredWordsCount необходимое количество слов
     */
    public AddWordResponse(List<WordDto> words, int requiredWordsCount) {
        this.screenType = "add_word";
        this.words = words;
        this.requiredWordsCount = requiredWordsCount;
    }
}
