package com.betgroup.backend.dtos.study;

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
     * Набор пар: список слов и соответствующих переводов.
     */
    @Data
    @Schema(description = "Набор пар слов и переводов")
    public static class Pairs {

        @Schema(description = "Список идентификаторов записей словаря, параллельный списку слов")
        private List<Long> wordIds;

        @Schema(description = "Список слов на изучаемом языке")
        private List<String> text;

        @Schema(description = "Список переводов")
        private List<String> translation;
    }
}
