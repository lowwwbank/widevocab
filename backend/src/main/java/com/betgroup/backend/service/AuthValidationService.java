package com.betgroup.backend.service;

import com.betgroup.backend.exception_handling.EmailValidationException;
import com.betgroup.backend.exception_handling.PasswordValidationException;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Сервис валидации данных аутентификации.
 * Проверяет корректность email, пароля и поддерживаемость языка.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthValidationService {

    private final UserService userService;
    private final LocaleService localeService;

    private static final Pattern EMAIL_REGEX = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    );

    /**
     * Валидирует email: проверяет формат и уникальность.
     *
     * @param email адрес электронной почты для проверки
     * @throws EmailValidationException если email некорректен или уже занят
     */
    public void validateEmail(String email) {
        if (email == null || email.isBlank() || !EMAIL_REGEX.matcher(email).matches()) {
            log.warn("Некорректный формат email");
            throw new EmailValidationException(EmailValidationException.ErrorCode.INVALID_FORMAT);
        }

        if (userService.findUserOptionalByEmail(email).isPresent()) {
            log.warn("Попытка регистрации с уже существующим email");
            throw new EmailValidationException(EmailValidationException.ErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    /**
     * Валидирует пароль: проверяет длину и наличие обязательных символов.
     *
     * @param password пароль для проверки
     * @throws PasswordValidationException если пароль не соответствует требованиям
     */
    public void validatePassword(String password) throws PasswordValidationException {
        if (password == null || password.isBlank() || password.length() < 8) {
            log.warn("Пароль не прошёл валидацию: слишком короткий");
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.TOO_SHORT);
        }

        if (!password.matches(".*\\d.*")) {
            log.warn("Пароль не прошёл валидацию: отсутствует цифра");
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.MISSING_DIGIT);
        }

        if (!password.matches(".*\\p{Lu}.*")) {
            log.warn("Пароль не прошёл валидацию: отсутствует заглавная буква");
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.MISSING_UPPERCASE);
        }
        if (!password.matches(".*\\p{Ll}.*")) {
            log.warn("Пароль не прошёл валидацию: отсутствует строчная буква");
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.MISSING_LOWERCASE);
        }
    }

    /**
     * Валидирует код языка: проверяет наличие в списке поддерживаемых.
     *
     * @param language код языка для проверки
     * @throws UnsupportedLanguageException если язык не поддерживается
     */
    public void validateLanguage(String language) {
        if (language == null || language.isBlank() || !localeService.isSupported(language)) {
            log.warn("Неподдерживаемый язык: {}", language);
            throw new UnsupportedLanguageException();
        }
    }
}
