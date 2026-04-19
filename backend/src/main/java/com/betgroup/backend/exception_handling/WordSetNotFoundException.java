package com.betgroup.backend.exception_handling;

/**
 * Исключение, выбрасываемое когда набор слов не найден.
 */
public class WordSetNotFoundException extends RuntimeException {

    /**
     * Создаёт исключение без сообщения.
     */
    public WordSetNotFoundException() {}

    /**
     * Создаёт исключение с описанием причины.
     *
     * @param message сообщение об ошибке
     */
    public WordSetNotFoundException(String message) {
        super(message);
    }
}
