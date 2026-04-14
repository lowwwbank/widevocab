package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Исключение при ошибке валидации пароля.
 * Содержит код ошибки для определения конкретного нарушения требований.
 */
@Getter
@AllArgsConstructor
public class PasswordValidationException extends RuntimeException {
    private final ErrorCode errorCode;

    /**
     * Коды ошибок валидации пароля.
     */
    public enum ErrorCode {
        /** Пароль слишком короткий (менее 8 символов). */
        TOO_SHORT,
        /** Пароль не содержит цифру. */
        MISSING_DIGIT,
        /** Пароль не содержит заглавную букву. */
        MISSING_UPPERCASE,
        /** Пароль не содержит строчную букву. */
        MISSING_LOWERCASE
    }
}
