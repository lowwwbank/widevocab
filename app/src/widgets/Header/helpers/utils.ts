import {PasswordValidationError} from "./types";

export const emailValidator = (email: string): boolean => (
    /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,6}$/.test(email)
);


export const validatePassword = (password: string): void => {
    if (!password || password.trim().length === 0 || password.length < 8) {
        throw new Error(PasswordValidationError.TOO_SHORT);
    }

    if (!/\d/.test(password)) {
        throw new Error(PasswordValidationError.MISSING_DIGIT);
    }

    // Проверка на заглавные буквы в любом языке (Unicode)
    if (!/\p{Lu}/u.test(password)) {
        throw new Error(PasswordValidationError.MISSING_UPPERCASE);
    }

    // Проверка на строчные буквы в любом языке (Unicode)
    if (!/\p{Ll}/u.test(password)) {
        throw new Error(PasswordValidationError.MISSING_LOWERCASE);
    }
};