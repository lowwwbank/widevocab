package com.betgroup.backend.dtos.study;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Элемент xpBreakdown: одна строка наград на экране результата.
 * Поля {@code count} и {@code unitAmount} заполняются только для типов с unit-формулой
 * (correct_answers, new_words, reviewed_words, word_mastered) — у бонусов
 * (perfect_session, daily_goal) приходит только {@code amount}.
 *
 * @param type        тип строки (стабильный string-enum)
 * @param amount      сумма XP по этой строке
 * @param count       количество вех / слов (null для бонусов)
 * @param unitAmount  XP за одну веху / одно слово (null для бонусов)
 */
@Schema(description = "Строка xpBreakdown — компонент награды за сессию")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record XpBreakdownItem(

        @Schema(description = "Тип строки breakdown", example = "correct_answers")
        XpBreakdownType type,

        @Schema(description = "Сумма XP по строке", example = "60")
        int amount,

        @Schema(description = "Количество вех / слов (null для бонусов)", example = "20")
        Integer count,

        @Schema(description = "XP за одну веху / одно слово (null для бонусов)", example = "3")
        Integer unitAmount
) {
}
