package com.betgroup.backend.exception_handling;

import com.betgroup.backend.dtos.OkApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {
    private final MessageSource messageSource;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex, Locale locale) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        String message = messageSource.getMessage("error.internal", null, locale);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new OkApiResponse(false, message));
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<?> handleUsernameNotFound(UsernameNotFoundException ex, Locale locale) {
        log.warn("UsernameNotFoundException: {}", ex.getMessage());
        String message = messageSource.getMessage("error.auth.user.not.found", null, locale);
        return new ResponseEntity<>(new OkApiResponse(message), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AvatarUploadException.class)
    public ResponseEntity<?> handleAvatarErrors(AvatarUploadException ex, Locale locale) {
        String messageKey = switch (ex.getErrorCode()) {
            case EMPTY_FILE -> "error.avatar.empty";
            case INVALID_TYPE -> "error.avatar.invalid_type";
            case FILE_TOO_LARGE -> "error.avatar.too_large";
            case SAVE_FAILED -> "error.avatar.save_failed";
        };

        String localizedMessage = messageSource.getMessage(messageKey, null, locale);
        return ResponseEntity.badRequest().body(new OkApiResponse(localizedMessage));
    }

    @ExceptionHandler(EmailValidationException.class)
    public ResponseEntity<?> handleEmailError(EmailValidationException ex, Locale locale) {
        String msg = messageSource.getMessage(
                "error.email." + ex.getErrorCode().name().toLowerCase(), null, locale
        );
        return ResponseEntity.badRequest().body(new OkApiResponse(msg));
    }

    @ExceptionHandler(PasswordValidationException.class)
    public ResponseEntity<Object> handlePasswordValidationException(
            PasswordValidationException ex, Locale locale) {

        String message = messageSource.getMessage(
                "error.password." + ex.getErrorCode().name().toLowerCase(),
                null,
                locale
        );

        return ResponseEntity.badRequest().body(new OkApiResponse(message));
    }


    @ExceptionHandler(UnsupportedLanguageException.class)
    public ResponseEntity<?> handleUnsupportedLanguage(UnsupportedLanguageException ex, Locale locale) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(new OkApiResponse(messageSource.getMessage("error.language.unsupported", null, locale)));
    }

    @ExceptionHandler(WordNotFoundException.class)
    public ResponseEntity<?> handleWordNotFound(WordNotFoundException ex, Locale locale) {
        String message = messageSource.getMessage("error.word.not.found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(message));
    }

    @ExceptionHandler(StudySessionNotFoundException.class)
    public ResponseEntity<?> handleStudySessionNotFound(StudySessionNotFoundException ex, Locale locale) {
        String message = messageSource.getMessage("error.study.session.not_found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(false, message));
    }

    @ExceptionHandler(NoWordsSelectedException.class)
    public ResponseEntity<?> handleNoWordsSelected(NoWordsSelectedException ex, Locale locale) {
        String message = messageSource.getMessage("error.study.no_words_selected", null, locale);
        return ResponseEntity.badRequest().body(new OkApiResponse(false, message));
    }

    @ExceptionHandler(UserDictionaryNotFoundException.class)
    public ResponseEntity<?> handleUserDictionaryNotFound(UserDictionaryNotFoundException ex, Locale locale) {
        String message = messageSource.getMessage("error.dictionary.not.found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(message));
    }

    @ExceptionHandler(YandexApiException.class)
    public ResponseEntity<?> handleYandexApi(YandexApiException ex, Locale locale) {
        Map<YandexApiException.ErrorCode, String> keyMap = Map.of(
                YandexApiException.ErrorCode.TRANSLATION_FAILED, "error.yandex.translation_failed",
                YandexApiException.ErrorCode.LANG_DETECTION_FAILED, "error.yandex.lang_detection_failed",
                YandexApiException.ErrorCode.SYNTHESIS_FAILED, "error.yandex.synthesis_failed"
        );
        String key = keyMap.getOrDefault(ex.getErrorCode(), "error.internal");
        String message = messageSource.getMessage(key, null, locale);
        log.error("Yandex API error: {}", ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new OkApiResponse(message));
    }

    @ExceptionHandler(UnsupportedStateException.class)
    public ResponseEntity<?> handleUnsupportedState(UnsupportedStateException ex, Locale locale) {
        log.error("UnsupportedStateException", ex);
        String message = messageSource.getMessage("error.internal", null, locale);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new OkApiResponse(message));
    }

}
