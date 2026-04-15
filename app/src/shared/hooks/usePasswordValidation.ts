import {useMemo} from "react";

export interface PasswordChecks {
    minLength: boolean;
    hasDigit: boolean;
    hasUppercase: boolean;
    hasLowercase: boolean;
}

interface UsePasswordValidationResult {
    checks: PasswordChecks;
    isValid: boolean;
}

export const usePasswordValidation = (password: string): UsePasswordValidationResult => {
    const checks = useMemo<PasswordChecks>(() => ({
        minLength: password.length >= 8,
        hasDigit: /\d/.test(password),
        hasUppercase: /\p{Lu}/u.test(password),
        hasLowercase: /\p{Ll}/u.test(password),
    }), [password]);

    const isValid =
        checks.minLength && checks.hasDigit && checks.hasUppercase && checks.hasLowercase;

    return {checks, isValid};
};
