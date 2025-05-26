package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class YandexApiException extends RuntimeException{
    private final ErrorCode errorCode;

    public enum ErrorCode {
        TRANSLATION_FAILED,
        LANG_DETECTION_FAILED,
        SYNTHESIS_FAILED
    }
}
