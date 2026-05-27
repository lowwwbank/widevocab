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

    @Schema(description = "Есть ли ещё доступные слова после текущей порции")
    private boolean hasMoreWords;

    /**
     * Создаёт ответ для экрана добавления слов.
     *
     * @param words список слов для добавления
     * @param requiredWordsCount необходимое количество слов
     * @param hasMoreWords есть ли ещё доступные слова
     */
    public AddWordResponse(List<WordDto> words, int requiredWordsCount, boolean hasMoreWords) {
        this.screenType = "add_word";
        this.words = words;
        this.requiredWordsCount = requiredWordsCount;
        this.hasMoreWords = hasMoreWords;
    }
}
