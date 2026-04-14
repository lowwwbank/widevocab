package com.betgroup.backend.service.repetition;

import com.betgroup.backend.entities.Word;

/**
 * Стратегия интервального повторения слов.
 * Определяет, когда слово готово к повторению и когда оно считается полностью выученным.
 */
public interface RepetitionStrategy {

    /**
     * Возвращает идентификатор алгоритма.
     *
     * @return алгоритм повторения
     */
    RepetitionAlgorithm getAlgorithm();

    /**
     * Определяет, готово ли слово к очередному повторению.
     *
     * @param word слово для проверки
     * @return true если пора повторить
     */
    boolean isReadyForReview(Word word);

    /**
     * Определяет, завершены ли все повторения и слово выучено окончательно.
     *
     * @param word слово для проверки
     * @return true если все повторения пройдены
     */
    boolean isFullyLearned(Word word);
}
