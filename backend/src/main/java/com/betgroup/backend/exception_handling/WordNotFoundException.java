package com.betgroup.backend.exception_handling;

/**
 * Исключение, выбрасываемое когда слово не найдено в словаре.
 */
public class WordNotFoundException extends RuntimeException {

    /**
     * Создаёт исключение без сообщения.
     */
    public WordNotFoundException() {}

    /**
     * Создаёт исключение с описанием причины.
     *
     * @param message сообщение об ошибке
     */
    public WordNotFoundException(String message) {
        super(message);
    }
}
