package com.betgroup.backend.exception_handling;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Исключение при ошибке загрузки аватара.
 * Содержит код ошибки для определения конкретной причины.
 */
@Getter
@AllArgsConstructor
public class AvatarUploadException extends RuntimeException {
    private final ErrorCode errorCode;

    /**
     * Коды ошибок загрузки аватара.
     */
    public enum ErrorCode {
        /** Пустой файл. */
        EMPTY_FILE,
        /** Недопустимый тип файла. */
        INVALID_TYPE,
        /** Файл превышает допустимый размер. */
        FILE_TOO_LARGE,
        /** Ошибка сохранения файла на диск. */
        SAVE_FAILED
    }
}
