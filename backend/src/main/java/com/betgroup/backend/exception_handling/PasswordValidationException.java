package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PasswordValidationException extends RuntimeException {
    private final ErrorCode errorCode;

    public enum ErrorCode {
        TOO_SHORT,
        MISSING_DIGIT,
        MISSING_UPPERCASE,
        MISSING_LOWERCASE
    }
}
