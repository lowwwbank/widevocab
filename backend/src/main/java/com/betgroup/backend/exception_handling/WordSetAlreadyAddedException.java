package com.betgroup.backend.exception_handling;

/**
 * Исключение, выбрасываемое при попытке добавить набор, уже добавленный пользователю.
 */
public class WordSetAlreadyAddedException extends RuntimeException {

    /**
     * Создаёт исключение без сообщения.
     */
    public WordSetAlreadyAddedException() {}

    /**
     * Создаёт исключение с описанием причины.
     *
     * @param message сообщение об ошибке
     */
    public WordSetAlreadyAddedException(String message) {
        super(message);
    }
}
