package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Ответ с данными для экрана результатов обучения.
 * Содержит сводку XP, разбивку наград (xpBreakdown), счётчики правильных ответов / ошибок
 * и стейт сессии для подбора title/subtitle на фронте.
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
            example = "210")
    private int earnedXp;

    @Schema(description = "Флаг: сессия без ошибок (бонус начислен)", example = "true")
    private boolean perfectBonus;

    @Schema(description = "Сырое количество правильных ответов на проверочных этапах",
            example = "20")
    private int correctAnswersCount;

    @Schema(description = "Чистые правильные ответы: max(correctAnswersCount - mistakesCount, 0)",
            example = "20")
    private int cleanCorrectAnswersCount;

    @Schema(description = "Количество ошибок на проверочных этапах", example = "0")
    private int mistakesCount;

    @Schema(description = "Количество слов в сессии", example = "5")
    private int wordsCount;

    @Schema(description = "Разбивка XP по источникам в стабильном порядке. Элементы с amount == 0 не сериализуются")
    private List<XpBreakdownItem> xpBreakdown;

    /**
     * Создаёт ответ для экрана результатов.
     *
     * @param resultState              стейт сессии (study/repeat × perfect/with-mistakes)
     * @param earnedXp                 итоговый XP за сессию (= сумме xpBreakdown[].amount)
     * @param perfectBonus             выдан ли бонус за сессию без ошибок
     * @param correctAnswersCount      сырое количество правильных ответов
     * @param cleanCorrectAnswersCount чистые правильные ответы (max(correct - mistakes, 0))
     * @param mistakesCount            количество ошибок
     * @param wordsCount               количество слов в сессии
     * @param xpBreakdown              упорядоченный список элементов breakdown
     */
    public ResultResponse(ResultState resultState,
                          int earnedXp,
                          boolean perfectBonus,
                          int correctAnswersCount,
                          int cleanCorrectAnswersCount,
                          int mistakesCount,
                          int wordsCount,
                          List<XpBreakdownItem> xpBreakdown) {
        this.screenType = "result";
        this.resultState = resultState;
        this.earnedXp = earnedXp;
        this.perfectBonus = perfectBonus;
        this.correctAnswersCount = correctAnswersCount;
        this.cleanCorrectAnswersCount = cleanCorrectAnswersCount;
        this.mistakesCount = mistakesCount;
        this.wordsCount = wordsCount;
        this.xpBreakdown = xpBreakdown;
    }
}
