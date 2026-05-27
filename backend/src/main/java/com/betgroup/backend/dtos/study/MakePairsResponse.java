package com.betgroup.backend.dtos.study;

import com.betgroup.backend.dtos.WordAudioDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ с данными для экрана составления пар слово-перевод.
 * Содержит пары текстов и их переводов.
 */
@Data
@Schema(description = "Ответ с данными для экрана составления пар слово-перевод")
public class MakePairsResponse {

    @Schema(description = "Тип экрана (всегда 'make_pairs')")
    private String screenType;

    @Schema(description = "Пары слов и переводов")
    private Pairs pairs;

    /**
     * Создаёт ответ для экрана составления пар.
     *
     * @param pairs пары слов и переводов
     */
    public MakePairsResponse(Pairs pairs) {
        this.screenType = "make_pairs";
        this.pairs = pairs;
    }

    /**
     * Набор пар: список слов с идентификаторами и отдельный список переводов.
     */
    @Data
    @Schema(description = "Набор пар слов и переводов")
    public static class Pairs {

        @Schema(description = "Список слов на изучаемом языке с идентификаторами записей словаря")
        private List<WordItem> words;

        @Schema(description = "Список переводов (порядок перемешан независимо)")
        private List<String> translation;
    }

    /**
     * Связка идентификатора записи словаря, текста слова на изучаемом языке и аудио произношения.
     */
    @Data
    @Schema(description = "Слово с идентификатором записи словаря")
    public static class WordItem {

        @Schema(description = "Идентификатор записи слова в словаре пользователя")
        private Long wordId;

        @Schema(description = "Слово на изучаемом языке")
        private String text;

        @Schema(description = "Аудиозапись произношения (null для языков без backend TTS — фронт использует SpeechSynthesis)")
        private WordAudioDto audio;
    }
}
