package com.betgroup.backend.dtos.study;

/**
 * Тир качества слова в сессии — функция числа проверочных стадий, на которых
 * слово промахнулось. Единый источник правды для маппинга «число промах-стадий → тир»
 * (вместо разбросанных {@code if}). Используется для тир-счётчиков на RESULT-экране.
 */
public enum WordTier {

    /** 0 промах-стадий — слово пройдено идеально. */
    PERFECT,

    /** 1 промах-стадия — мелкая ошибка, слово знают. */
    CLEAN,

    /** 2 промах-стадии — приемлемо, есть над чем поработать. */
    ACCEPTABLE,

    /** 3+ промах-стадий — слово пройдено грязно. */
    DIRTY;

    /**
     * Возвращает тир по числу проверочных стадий с промахом.
     *
     * @param mistakeStages число различных проверочных стадий, на которых был промах
     * @return соответствующий тир (0→PERFECT, 1→CLEAN, 2→ACCEPTABLE, 3+→DIRTY)
     */
    public static WordTier from(int mistakeStages) {
        if (mistakeStages <= 0) {
            return PERFECT;
        }
        if (mistakeStages == 1) {
            return CLEAN;
        }
        if (mistakeStages == 2) {
            return ACCEPTABLE;
        }
        return DIRTY;
    }
}
