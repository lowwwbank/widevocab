package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AvatarUploadException extends RuntimeException {
    private final ErrorCode errorCode;

    public enum ErrorCode {
        EMPTY_FILE,
        INVALID_TYPE,
        FILE_TOO_LARGE,
        SAVE_FAILED
    }
}