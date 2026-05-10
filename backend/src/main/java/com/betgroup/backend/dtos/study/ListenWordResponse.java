package com.betgroup.backend.dtos.study;

import com.betgroup.backend.dtos.WordAudioDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Ответ с данными для экрана прослушивания слова.
 * Содержит список упражнений на аудирование.
 */
@Data
@Schema(description = "Ответ с данными для экрана прослушивания слова")
public class ListenWordResponse {

    @Schema(description = "Тип экрана (всегда 'listen_word')")
    private String screenType;

    @Schema(description = "Список упражнений на аудирование")
    private List<Exercise> exercises;

    /**
     * Создаёт ответ для экрана прослушивания слова.
     *
     * @param exercises список упражнений
     */
    public ListenWordResponse(List<Exercise> exercises) {
        this.screenType = "listen_word";
        this.exercises = exercises;
    }

    /**
     * Упражнение на прослушивание и ввод слова.
     */
    @Data
    @Schema(description = "Упражнение на прослушивание и ввод слова")
    public static class Exercise {

        @Schema(description = "Идентификатор записи слова в словаре пользователя")
        private Long wordId;

        @Schema(description = "Аудиозапись произношения (null для языков без backend TTS)")
        private WordAudioDto audio;

        @Schema(description = "Слово на изучаемом языке (для SpeechSynthesis fallback)")
        private String word;

        @Schema(description = "Максимальная длина вводимого слова")
        private int maxLength;

        @Schema(description = "Карта букв слова со счётчиком вхождений; null для не-русской пары")
        private Map<String, Integer> letters;
    }
}
