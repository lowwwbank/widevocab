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

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {
    private final MessageSource messageSource;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new OkApiResponse(false, ex.getClass().getSimpleName() + ": " + ex.getMessage()));
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<?> handleUsernameNotFound(UsernameNotFoundException ex) {
        return new ResponseEntity<>(new OkApiResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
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
        log.error(ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(new OkApiResponse(message));
    }

}
