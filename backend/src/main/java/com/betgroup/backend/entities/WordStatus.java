package com.betgroup.backend.entities;

/**
 * Статус изучения слова в словаре пользователя.
 */
public enum WordStatus {
    /** Новое слово, ещё не изучалось. */
    NEW,

    /**
     * Слово необходимо повторить.
     * */
    LEARNING,

    /**
     * Слово полностью выучено или повторено.
     * */
    LEARNED
}
