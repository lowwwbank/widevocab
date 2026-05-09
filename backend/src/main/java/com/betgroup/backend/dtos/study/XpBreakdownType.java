package com.betgroup.backend.dtos.study;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Тип строки в xpBreakdown ответа RESULT-экрана. Стабильный string-enum;
 * фронт маппит значения на i18n-ключи widget.Result.xpBreakdown.{value}.
 */
public enum XpBreakdownType {

    CORRECT_ANSWERS("correct_answers"),
    NEW_WORDS("new_words"),
    REVIEWED_WORDS("reviewed_words"),
    WORD_MASTERED("word_mastered"),
    PERFECT_SESSION("perfect_session"),
    DAILY_GOAL("daily_goal");

    private final String value;

    XpBreakdownType(String value) {
        this.value = value;
    }

    @JsonValue
    public String toValue() {
        return value;
    }
}
