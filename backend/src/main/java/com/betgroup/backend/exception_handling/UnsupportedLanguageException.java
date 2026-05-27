package com.betgroup.backend.exception_handling;

/**
 * Исключение, выбрасываемое при попытке использовать неподдерживаемый язык.
 */
public class UnsupportedLanguageException extends RuntimeException {

    /**
     * Создаёт исключение без подробностей.
     */
    public UnsupportedLanguageException() {
        super();
    }

    /**
     * Создаёт исключение с уточняющим сообщением для логов.
     *
     * @param message пояснение причины (для логов, не отдаётся клиенту)
     */
    public UnsupportedLanguageException(String message) {
        super(message);
    }
}
