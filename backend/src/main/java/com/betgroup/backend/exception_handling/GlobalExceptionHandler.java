package com.betgroup.backend.exception_handling;

import com.betgroup.backend.dtos.OkApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;
import java.util.Map;

/**
 * Глобальный обработчик исключений для всех REST-контроллеров.
 * Перехватывает ошибки, логирует их со стектрейсом и возвращает локализованные сообщения клиенту.
 */
@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {
    private final MessageSource messageSource;

    /**
     * Обрабатывает все непредвиденные исключения.
     *
     * @param ex     перехваченное исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 500 и локализованным сообщением об ошибке
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex, Locale locale) {
        log.error("Необработанное исключение", ex);
        String message = messageSource.getMessage("error.internal", null, locale);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new OkApiResponse(false, message));
    }

    /**
     * Обрабатывает ошибку «пользователь не найден».
     *
     * @param ex     исключение с информацией о ненайденном пользователе
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 404
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<?> handleUsernameNotFound(UsernameNotFoundException ex, Locale locale) {
        log.warn("Пользователь не найден: {}", ex.getMessage());
        String message = messageSource.getMessage("error.auth.user.not.found", null, locale);
        return new ResponseEntity<>(new OkApiResponse(message), HttpStatus.NOT_FOUND);
    }

    /**
     * Обрабатывает ошибки загрузки аватара.
     *
     * @param ex     исключение с кодом ошибки загрузки
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(AvatarUploadException.class)
    public ResponseEntity<?> handleAvatarErrors(AvatarUploadException ex, Locale locale) {
        log.warn("Ошибка загрузки аватара: {}", ex.getErrorCode());
        String messageKey = switch (ex.getErrorCode()) {
            case EMPTY_FILE -> "error.avatar.empty";
            case INVALID_TYPE -> "error.avatar.invalid_type";
            case FILE_TOO_LARGE -> "error.avatar.too_large";
            case SAVE_FAILED -> "error.avatar.save_failed";
        };

        String localizedMessage = messageSource.getMessage(messageKey, null, locale);
        return ResponseEntity.badRequest().body(new OkApiResponse(localizedMessage));
    }

    /**
     * Обрабатывает ошибки валидации email.
     *
     * @param ex     исключение с кодом ошибки валидации
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(EmailValidationException.class)
    public ResponseEntity<?> handleEmailError(EmailValidationException ex, Locale locale) {
        log.warn("Ошибка валидации email: {}", ex.getErrorCode());
        String msg = messageSource.getMessage(
                "error.email." + ex.getErrorCode().name().toLowerCase(), null, locale
        );
        return ResponseEntity.badRequest().body(new OkApiResponse(msg));
    }

    /**
     * Обрабатывает ошибки валидации пароля.
     *
     * @param ex     исключение с кодом ошибки валидации
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(PasswordValidationException.class)
    public ResponseEntity<Object> handlePasswordValidationException(
            PasswordValidationException ex, Locale locale) {
        log.warn("Ошибка валидации пароля: {}", ex.getErrorCode());
        String message = messageSource.getMessage(
                "error.password." + ex.getErrorCode().name().toLowerCase(),
                null,
                locale
        );

        return ResponseEntity.badRequest().body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибку неподдерживаемого языка.
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(UnsupportedLanguageException.class)
    public ResponseEntity<?> handleUnsupportedLanguage(UnsupportedLanguageException ex, Locale locale) {
        log.error("Неподдерживаемый язык: {}", ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(new OkApiResponse(messageSource.getMessage("error.language.unsupported", null, locale)));
    }

    /**
     * Обрабатывает ошибку «слово не найдено».
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 404
     */
    @ExceptionHandler(WordNotFoundException.class)
    public ResponseEntity<?> handleWordNotFound(WordNotFoundException ex, Locale locale) {
        log.warn("Слово не найдено", ex);
        String message = messageSource.getMessage("error.word.not.found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(message));
    }

    /**
     * При попытке удалить пример другого слова (cross-word delete) маппится в 404,
     * не 403 — чтобы не палить чужие id.
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 404
     */
    @ExceptionHandler(WordExampleNotFoundException.class)
    public ResponseEntity<OkApiResponse> handleWordExampleNotFound(WordExampleNotFoundException ex, Locale locale) {
        log.warn("Пример использования не найден", ex);
        String message = messageSource.getMessage("error.word.example.not.found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибку «набор слов не найден».
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 404
     */
    @ExceptionHandler(WordSetNotFoundException.class)
    public ResponseEntity<?> handleWordSetNotFound(WordSetNotFoundException ex, Locale locale) {
        log.warn("Набор слов не найден: {}", ex.getMessage());
        String message = messageSource.getMessage("error.wordset.not.found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибку «набор уже добавлен».
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 409
     */
    @ExceptionHandler(WordSetAlreadyAddedException.class)
    public ResponseEntity<?> handleWordSetAlreadyAdded(WordSetAlreadyAddedException ex, Locale locale) {
        log.warn("Набор уже добавлен: {}", ex.getMessage());
        String message = messageSource.getMessage("error.wordset.already.added", null, locale);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибку «набор не был добавлен».
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 409
     */
    @ExceptionHandler(WordSetNotAddedException.class)
    public ResponseEntity<?> handleWordSetNotAdded(WordSetNotAddedException ex, Locale locale) {
        log.warn("Набор не был добавлен: {}", ex.getMessage());
        String message = messageSource.getMessage("error.wordset.not.added", null, locale);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает отказ в доступе (например, при нехватке роли в {@code @PreAuthorize}).
     *
     * @param ex исключение Spring Security
     * @return ответ с кодом 403
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Отказ в доступе: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new OkApiResponse("Access denied"));
    }

    /**
     * Обрабатывает ошибки валидации {@code @Valid}-аргументов контроллера.
     *
     * @param ex исключение с информацией о нарушениях
     * @return ответ с кодом 400 и первой причиной из списка нарушений
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse("Validation failed");
        log.warn("Ошибка валидации: {}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает неподдерживаемую категорию при прямом выбрасывании исключения.
     *
     * @param ex     исключение с неизвестным значением
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(UnsupportedCategoryException.class)
    public ResponseEntity<?> handleUnsupportedCategory(UnsupportedCategoryException ex, Locale locale) {
        return buildUnsupportedCategoryResponse(ex.getAttempted(), locale);
    }

    /**
     * Обрабатывает ошибки десериализации JSON. Если корневая причина — {@link UnsupportedCategoryException}
     * (например, невалидный {@code category} в теле запроса), возвращает локализованное 400-сообщение.
     * Иначе — общее 400.
     *
     * @param ex     исключение десериализации
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, Locale locale) {
        Throwable cause = ex.getCause();
        while (cause != null) {
            if (cause instanceof UnsupportedCategoryException unsupportedCategory) {
                return buildUnsupportedCategoryResponse(unsupportedCategory.getAttempted(), locale);
            }
            cause = cause.getCause();
        }
        log.warn("Невозможно десериализовать тело запроса: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new OkApiResponse("Invalid request payload"));
    }

    private ResponseEntity<?> buildUnsupportedCategoryResponse(String attempted, Locale locale) {
        log.warn("Неизвестная категория: {}", attempted);
        String message = messageSource.getMessage(
                "error.catalog.category.unsupported",
                new Object[]{attempted},
                locale);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибку «лига не найдена» (несуществующий или некорректный {@code leagueId}).
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(LeagueNotFoundException.class)
    public ResponseEntity<?> handleLeagueNotFound(LeagueNotFoundException ex, Locale locale) {
        log.warn("Лига не найдена");
        String message = messageSource.getMessage("error.league.not.found", null, locale);
        return ResponseEntity.badRequest().body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибку «учебная сессия не найдена».
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 404
     */
    @ExceptionHandler(StudySessionNotFoundException.class)
    public ResponseEntity<?> handleStudySessionNotFound(StudySessionNotFoundException ex, Locale locale) {
        log.warn("Учебная сессия не найдена", ex);
        String message = messageSource.getMessage("error.study.session.not_found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(false, message));
    }

    /**
     * Обрабатывает ошибку «не выбрано ни одного слова».
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 400
     */
    @ExceptionHandler(NoWordsSelectedException.class)
    public ResponseEntity<?> handleNoWordsSelected(NoWordsSelectedException ex, Locale locale) {
        log.warn("Не выбрано ни одного слова для изучения", ex);
        String message = messageSource.getMessage("error.study.no_words_selected", null, locale);
        return ResponseEntity.badRequest().body(new OkApiResponse(false, message));
    }

    /**
     * Обрабатывает ошибку «словарь пользователя не найден».
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 404
     */
    @ExceptionHandler(UserDictionaryNotFoundException.class)
    public ResponseEntity<?> handleUserDictionaryNotFound(UserDictionaryNotFoundException ex, Locale locale) {
        log.error("Словарь пользователя не найден", ex);
        String message = messageSource.getMessage("error.dictionary.not.found", null, locale);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибки взаимодействия с Yandex API.
     *
     * @param ex     исключение с кодом ошибки
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 502
     */
    @ExceptionHandler(YandexApiException.class)
    public ResponseEntity<?> handleYandexApi(YandexApiException ex, Locale locale) {
        Map<YandexApiException.ErrorCode, String> keyMap = Map.of(
                YandexApiException.ErrorCode.TRANSLATION_FAILED, "error.yandex.translation_failed",
                YandexApiException.ErrorCode.LANG_DETECTION_FAILED, "error.yandex.lang_detection_failed",
                YandexApiException.ErrorCode.SYNTHESIS_FAILED, "error.yandex.synthesis_failed"
        );
        String key = keyMap.getOrDefault(ex.getErrorCode(), "error.internal");
        String message = messageSource.getMessage(key, null, locale);
        log.error("Ошибка Yandex API: {}", ex.getErrorCode(), ex);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new OkApiResponse(message));
    }

    /**
     * Обрабатывает ошибку неподдерживаемого состояния слова.
     *
     * @param ex     исключение
     * @param locale локаль для локализации сообщения
     * @return ответ с кодом 500
     */
    @ExceptionHandler(UnsupportedStateException.class)
    public ResponseEntity<?> handleUnsupportedState(UnsupportedStateException ex, Locale locale) {
        log.error("Неподдерживаемое состояние слова", ex);
        String message = messageSource.getMessage("error.internal", null, locale);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new OkApiResponse(message));
    }

}
