package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EmailValidationException extends RuntimeException {
    private final ErrorCode errorCode;

    public enum ErrorCode {
        INVALID_FORMAT,
        EMAIL_ALREADY_EXISTS
    }
}