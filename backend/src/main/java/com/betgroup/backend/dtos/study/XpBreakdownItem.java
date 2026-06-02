package com.betgroup.backend.dtos.study;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Элемент xpBreakdown: одна строка наград на экране результата.
 * Поля {@code count} и {@code unitAmount} заполняются только для {@code word_mastered}
 * (плоская unit-формула count × unitAmount). У всех остальных строк XP градиентный
 * (new_words / reviewed_words — сумма per-word XP, зависящего от качества) либо
 * бонусный (perfect_session / good_session / daily_goal) — приходит только {@code amount},
 * а {@code count}/{@code unitAmount} равны null.
 *
 * @param type        тип строки (стабильный string-enum)
 * @param amount      сумма XP по этой строке
 * @param count       количество слов (только word_mastered; null для остальных)
 * @param unitAmount  XP за одно слово (только word_mastered; null для остальных)
 */
@Schema(description = "Строка xpBreakdown — компонент награды за сессию")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record XpBreakdownItem(

        @Schema(description = "Тип строки breakdown", example = "reviewed_words")
        XpBreakdownType type,

        @Schema(description = "Сумма XP по строке", example = "60")
        int amount,

        @Schema(description = "Количество вех / слов (null для бонусов)", example = "20")
        Integer count,

        @Schema(description = "XP за одну веху / одно слово (null для бонусов)", example = "3")
        Integer unitAmount
) {
}
