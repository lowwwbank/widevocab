package com.betgroup.backend.dtos.study;

/**
 * Стейт завершённой сессии для RESULT-экрана. Определяется парой (repeat, mistakesCount == 0).
 * Фронт маппит значение на i18n-ключи widget.Result.state.{value}.title и .subtitle.
 */
public enum ResultState {

    STUDY_PERFECT,
    STUDY_WITH_MISTAKES,
    REPEAT_PERFECT,
    REPEAT_WITH_MISTAKES;

    /**
     * Вычисляет стейт по паре (isRepeat, mistakesCount == 0).
     */
    public static ResultState from(boolean isRepeat, int mistakesCount) {
        boolean perfect = mistakesCount == 0;
        if (isRepeat) {
            return perfect ? REPEAT_PERFECT : REPEAT_WITH_MISTAKES;
        }
        return perfect ? STUDY_PERFECT : STUDY_WITH_MISTAKES;
    }
}
