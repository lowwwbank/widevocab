package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Исключение при ошибке валидации email.
 * Содержит код ошибки: некорректный формат или email уже занят.
 */
@Getter
@AllArgsConstructor
public class EmailValidationException extends RuntimeException {
    private final ErrorCode errorCode;

    /**
     * Коды ошибок валидации email.
     */
    public enum ErrorCode {
        /** Некорректный формат email. */
        INVALID_FORMAT,
        /** Email уже используется другим пользователем. */
        EMAIL_ALREADY_EXISTS
    }
}
