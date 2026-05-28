package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Ответ с данными для экрана ввода правописания.
 * Содержит список слов с доступными буквами для составления.
 */
@Data
@Schema(description = "Ответ с данными для экрана ввода правописания")
public class SpellingInputResponse {

    @Schema(description = "Тип экрана (всегда 'spelling_input')")
    private String screenType;

    @Schema(description = "Список слов с буквами для составления")
    private List<WordLetters> words;

    /**
     * Создаёт ответ для экрана ввода правописания.
     *
     * @param words список слов с буквами
     */
    public SpellingInputResponse(List<WordLetters> words) {
        this.screenType = "spelling_input";
        this.words = words;
    }

    /**
     * Слово на родном языке с набором букв на изучаемом языке для составления.
     */
    @Data
    @Schema(description = "Слово с набором букв для составления")
    public static class WordLetters {

        @Schema(description = "Идентификатор записи слова в словаре пользователя")
        private Long wordId;

        @Schema(description = "Слово на изучаемом языке для локальной позиционной валидации")
        private String studyLangWord;

        @Schema(description = "Слово на родном языке (для отображения)")
        private String userLangWord;

        @Schema(description = "Карта букв на изучаемом языке и их количества")
        private Map<String, Integer> letters;
    }
}
