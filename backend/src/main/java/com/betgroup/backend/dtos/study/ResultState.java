package com.betgroup.backend.dtos.study;

/**
 * Стейт завершённой сессии для RESULT-экрана. Определяется парой (repeat, perfect).
 * Фронт маппит значение на i18n-ключи widget.Result.state.{value}.title и .subtitle.
 */
public enum ResultState {

    STUDY_PERFECT,
    STUDY_WITH_MISTAKES,
    REPEAT_PERFECT,
    REPEAT_WITH_MISTAKES;

    /**
     * Вычисляет стейт по паре (isRepeat, perfect).
     *
     * @param isRepeat режим сессии (true — repeat, false — study)
     * @param perfect  сессия без единого промаха (totalMistakeStageEvents == 0)
     * @return стейт для подбора title/subtitle на фронте
     */
    public static ResultState from(boolean isRepeat, boolean perfect) {
        if (isRepeat) {
            return perfect ? REPEAT_PERFECT : REPEAT_WITH_MISTAKES;
        }
        return perfect ? STUDY_PERFECT : STUDY_WITH_MISTAKES;
    }
}
