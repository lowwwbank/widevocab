package com.betgroup.backend.exception_handling;

/**
 * Исключение, выбрасываемое при попытке удалить набор, не добавленный пользователю.
 */
public class WordSetNotAddedException extends RuntimeException {

    /**
     * Создаёт исключение без сообщения.
     */
    public WordSetNotAddedException() {}

    /**
     * Создаёт исключение с описанием причины.
     *
     * @param message сообщение об ошибке
     */
    public WordSetNotAddedException(String message) {
        super(message);
    }
}
