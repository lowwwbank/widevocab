package com.betgroup.backend.exception_handling;

/**
 * При попытке удалить пример, принадлежащий другому слову (cross-word delete),
 * бросается это же исключение — 404 вместо 403, чтобы не палить чужие id.
 */
public class WordExampleNotFoundException extends RuntimeException {

    /**
     * Создаёт исключение без сообщения.
     */
    public WordExampleNotFoundException() {}

    /**
     * Создаёт исключение с описанием причины.
     *
     * @param message сообщение об ошибке
     */
    public WordExampleNotFoundException(String message) {
        super(message);
    }
}
