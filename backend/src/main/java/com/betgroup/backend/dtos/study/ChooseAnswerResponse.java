package com.betgroup.backend.dtos.study;

import com.betgroup.backend.dtos.WordAudioDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ с данными для экрана выбора правильного ответа.
 * Содержит список слов с вариантами ответов.
 */
@Data
@Schema(description = "Ответ с данными для экрана выбора правильного ответа")
public class ChooseAnswerResponse {

    @Schema(description = "Тип экрана (всегда 'choose_answer')")
    private String screenType;

    @Schema(description = "Список слов с вариантами ответов")
    private List<Word> words;

    /**
     * Создаёт ответ для экрана выбора ответа.
     *
     * @param words список слов с вариантами
     */
    public ChooseAnswerResponse(List<Word> words) {
        this.screenType = "choose_answer";
        this.words = words;
    }

    /**
     * Слово с вариантами ответов для упражнения на выбор.
     */
    @Data
    @Schema(description = "Слово с вариантами ответов для упражнения")
    public static class Word {

        @Schema(description = "Идентификатор записи слова в словаре пользователя")
        private Long wordId;

        @Schema(description = "Слово на изучаемом языке")
        private String word;

        @Schema(description = "Аудиозапись произношения (null для языков без backend TTS)")
        private WordAudioDto audio;

        @Schema(description = "Список вариантов ответов")
        private List<String> options;
    }
}
