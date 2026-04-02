package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Исключение при ошибке взаимодействия с Yandex API.
 * Содержит код ошибки для определения конкретной операции, которая не удалась.
 */
@Getter
@AllArgsConstructor
public class YandexApiException extends RuntimeException{
    private final ErrorCode errorCode;

    /**
     * Коды ошибок Yandex API.
     */
    public enum ErrorCode {
        /** Ошибка перевода текста. */
        TRANSLATION_FAILED,
        /** Ошибка определения языка. */
        LANG_DETECTION_FAILED,
        /** Ошибка синтеза речи. */
        SYNTHESIS_FAILED
    }
}
