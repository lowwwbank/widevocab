package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Ответ с данными для экрана результатов обучения.
 * Содержит мотивационную фразу и сводку XP, начисленного за сессию.
 */
@Data
@Schema(description = "Ответ с данными для экрана результатов обучения")
public class ResultResponse {

    @Schema(description = "Тип экрана (всегда 'result')")
    private String screenType;

    @Schema(description = "Мотивационная фраза по итогам обучения")
    private String motivationalPhrase;

    @Schema(description = "XP, заработанное в этой сессии. 0 — если начисление не удалось или сессия была сброшена",
            example = "90")
    private int earnedXp;

    @Schema(description = "Флаг: сессия без ошибок (perfect session bonus начислен)", example = "false")
    private boolean perfectBonus;

    @Schema(description = "Количество правильных ответов на проверочных этапах (CHOOSE_ANSWER, SPELLING_INPUT, LISTEN_WORD, MAKE_PAIRS)",
            example = "20")
    private int correctAnswersCount;

    @Schema(description = "Количество ошибок на проверочных этапах", example = "2")
    private int mistakesCount;

    /**
     * Создаёт ответ для экрана результатов.
     *
     * @param motivationalPhrase  мотивационная фраза
     * @param earnedXp            начисленный XP за сессию
     * @param perfectBonus        выдан ли бонус за сессию без ошибок
     * @param correctAnswersCount количество правильных ответов
     * @param mistakesCount       количество ошибок
     */
    public ResultResponse(String motivationalPhrase,
                          int earnedXp,
                          boolean perfectBonus,
                          int correctAnswersCount,
                          int mistakesCount) {
        this.screenType = "result";
        this.motivationalPhrase = motivationalPhrase;
        this.earnedXp = earnedXp;
        this.perfectBonus = perfectBonus;
        this.correctAnswersCount = correctAnswersCount;
        this.mistakesCount = mistakesCount;
    }
}
