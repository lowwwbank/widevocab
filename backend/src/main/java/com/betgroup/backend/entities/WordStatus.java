package com.betgroup.backend.entities;

/**
 * Статус изучения слова в словаре пользователя.
 */
public enum WordStatus {
    /** Новое слово, ещё не изучалось. */
    NEW,
    /** Слово в процессе изучения. */
    LEARNING,
    /** Слово полностью выучено. */
    LEARNED
}
