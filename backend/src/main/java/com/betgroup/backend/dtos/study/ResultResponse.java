package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ с данными для экрана результатов обучения.
 * Содержит сводку XP, разбивку наград (xpBreakdown), тир-счётчики качества слов
 * (perfect/clean/acceptable/dirty) и стейт сессии для подбора title/subtitle на фронте.
 */
@Data
@Schema(description = "Ответ с данными для экрана результатов обучения")
public class ResultResponse {

    @Schema(description = "Тип экрана (всегда 'result')")
    private String screenType;

    @Schema(description = "Стейт завершённой сессии (study/repeat × perfect/with-mistakes)",
            example = "STUDY_PERFECT")
    private ResultState resultState;

    @Schema(description = "XP, заработанное в этой сессии. Равно сумме amount всех элементов xpBreakdown",
            example = "100")
    private int earnedXp;

    @Schema(description = "Флаг: сессия без единого промаха (perfect-бонус начислен)", example = "true")
    private boolean perfectBonus;

    @Schema(description = "Количество слов в сессии", example = "5")
    private int wordsCount;

    @Schema(description = "Слова без промахов (тир PERFECT, 0 промах-стадий)", example = "3")
    private int perfectWordsCount;

    @Schema(description = "Слова с одной промах-стадией (тир CLEAN)", example = "1")
    private int cleanWordsCount;

    @Schema(description = "Слова с двумя промах-стадиями (тир ACCEPTABLE)", example = "1")
    private int acceptableWordsCount;

    @Schema(description = "Слова с тремя и более промах-стадиями (тир DIRTY)", example = "0")
    private int dirtyWordsCount;

    @Schema(description = "Разбивка XP по источникам в стабильном порядке. Элементы с amount == 0 не сериализуются")
    private List<XpBreakdownItem> xpBreakdown;

    /**
     * Создаёт ответ для экрана результатов.
     *
     * @param resultState          стейт сессии (study/repeat × perfect/with-mistakes)
     * @param earnedXp             итоговый XP за сессию (= сумме xpBreakdown[].amount)
     * @param perfectBonus         выдан ли бонус за сессию без единого промаха
     * @param wordsCount           количество слов в сессии
     * @param perfectWordsCount    слова без промахов (тир PERFECT)
     * @param cleanWordsCount      слова с одной промах-стадией (тир CLEAN)
     * @param acceptableWordsCount слова с двумя промах-стадиями (тир ACCEPTABLE)
     * @param dirtyWordsCount      слова с тремя+ промах-стадиями (тир DIRTY)
     * @param xpBreakdown          упорядоченный список элементов breakdown
     */
    public ResultResponse(ResultState resultState,
                          int earnedXp,
                          boolean perfectBonus,
                          int wordsCount,
                          int perfectWordsCount,
                          int cleanWordsCount,
                          int acceptableWordsCount,
                          int dirtyWordsCount,
                          List<XpBreakdownItem> xpBreakdown) {
        this.screenType = "result";
        this.resultState = resultState;
        this.earnedXp = earnedXp;
        this.perfectBonus = perfectBonus;
        this.wordsCount = wordsCount;
        this.perfectWordsCount = perfectWordsCount;
        this.cleanWordsCount = cleanWordsCount;
        this.acceptableWordsCount = acceptableWordsCount;
        this.dirtyWordsCount = dirtyWordsCount;
        this.xpBreakdown = xpBreakdown;
    }
}
