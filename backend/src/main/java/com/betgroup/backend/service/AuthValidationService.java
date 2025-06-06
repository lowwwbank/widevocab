package com.betgroup.backend.service;

import com.betgroup.backend.exception_handling.EmailValidationException;
import com.betgroup.backend.exception_handling.PasswordValidationException;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthValidationService {

    private final UserService userService;
    private final LocaleService localeService;

    private static final Pattern EMAIL_REGEX = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    );

    public void validateEmail(String email) {
        if (email == null || email.isBlank() || !EMAIL_REGEX.matcher(email).matches()) {
            throw new EmailValidationException(EmailValidationException.ErrorCode.INVALID_FORMAT);
        }

        if (userService.findUserOptionalByEmail(email).isPresent()) {
            throw new EmailValidationException(EmailValidationException.ErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }
    public void validatePassword(String password) throws PasswordValidationException {
        if (password == null || password.isBlank() || password.length() < 8) {
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.TOO_SHORT);
        }

        if (!password.matches(".*\\d.*")) {
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.MISSING_DIGIT);
        }


        if (!password.matches(".*\\p{Lu}.*")) {
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.MISSING_UPPERCASE);
        }
        if (!password.matches(".*\\p{Ll}.*")) {
            throw new PasswordValidationException(PasswordValidationException.ErrorCode.MISSING_LOWERCASE);
        }
    }


    public void validateLanguage(String language) {
        if (language == null || language.isBlank() || !localeService.isSupported(language)) {
            throw new UnsupportedLanguageException();
        }
    }
}

