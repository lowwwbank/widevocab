import {type FC, type FormEvent, useEffect, useState} from "react";
import {apiService} from "@/shared/api";
import {Button, PasswordInput, PasswordChecklist} from "@/shared/ui";
import {usePasswordValidation} from "@/shared/hooks";
import {translations} from "../model/translations";
import {isAxiosError} from "axios";

interface IProps {
    lang: string;
    onBack: () => void;
}

const RESEND_COOLDOWN = 60;

export const ForgotPasswordForm: FC<IProps> = ({lang, onBack}) => {
    const t = translations[lang] ?? translations["ru"];

    // Step 1 — enter email; step 2 — enter code + new password; step 3 — success
    const [step, setStep] = useState<1 | 2 | 3>(1);
    const [email, setEmail] = useState("");
    const [code, setCode] = useState("");
    const [newPassword, setNewPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [passwordTouched, setPasswordTouched] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);
    const [resending, setResending] = useState(false);
    const [countdown, setCountdown] = useState(0);
    const {checks, isValid} = usePasswordValidation(newPassword);
    const passwordsMismatch = confirmPassword.length > 0 && newPassword !== confirmPassword;

    useEffect(() => {
        if (countdown <= 0) return;
        const timer = setTimeout(() => setCountdown(c => c - 1), 1000);
        return () => clearTimeout(timer);
    }, [countdown]);

    const handleSendCode = async (e: FormEvent) => {
        e.preventDefault();
        setError(null);
        setLoading(true);
        try {
            await apiService.auth.forgotPassword(email, lang);
            setStep(2);
            setCountdown(RESEND_COOLDOWN);
        } catch (err: unknown) {
            setError(
                isAxiosError(err)
                    ? err.response?.data?.errorMessage
                    : t["account.auth.error.unexpected"]
            );
        } finally {
            setLoading(false);
        }
    };

    const handleResend = async () => {
        if (countdown > 0 || resending) return;
        setError(null);
        setResending(true);
        try {
            await apiService.auth.forgotPassword(email, lang);
            setCountdown(RESEND_COOLDOWN);
        } catch (err: unknown) {
            setError(
                isAxiosError(err)
                    ? err.response?.data?.errorMessage
                    : t["account.auth.error.unexpected"]
            );
        } finally {
            setResending(false);
        }
    };

    const handleResetPassword = async (e: FormEvent) => {
        e.preventDefault();
        setError(null);

        if (newPassword !== confirmPassword) {
            setError(t["account.auth.forgot.error.mismatch"]);
            return;
        }

        setLoading(true);
        try {
            const response = await apiService.auth.resetPassword(email, code, newPassword, lang);
            if (response.ok) {
                setStep(3);
            } else {
                setError(response?.errorMessage || t["account.auth.error.unexpected"]);
            }
        } catch (err: unknown) {
            setError(
                isAxiosError(err)
                    ? err.response?.data?.errorMessage
                    : t["account.auth.error.unexpected"]
            );
        } finally {
            setLoading(false);
        }
    };

    if (step === 3) {
        return (
            <div className="text-white flex flex-col gap-4 sm:gap-6 w-full max-w-[360px]">
                <p className="text-[14px] text-[#A0A0A0] text-center">
                    {t["account.auth.forgot.success"]}
                </p>
                <Button
                    type="button"
                    text={t["account.auth.forgot.back"]}
                    variant="colored"
                    className="w-full"
                    onClick={onBack}
                />
            </div>
        );
    }

    if (step === 2) {
        return (
            <form
                className="text-white flex flex-col gap-4 sm:gap-6 w-full max-w-[360px]"
                onSubmit={handleResetPassword}
            >
                <p className="text-[14px] text-[#A0A0A0]">
                    {t["account.auth.forgot.sent"].replace("{email}", email)}
                </p>
                <div className="flex flex-col gap-4">
                    <div className="relative w-full">
                        <div className="flex justify-between gap-2 pointer-events-none">
                            {Array.from({length: 6}).map((_, i) => {
                                const isActive = i === code.length || (i === 5 && code.length === 6);
                                return (
                                    <div
                                        key={i}
                                        className={`flex-1 h-10 sm:h-12 flex items-center justify-center text-[16px] sm:text-[20px] text-white border-b-2 transition-colors ${isActive ? "border-[#F96443]" : "border-[#656565]"}`}
                                    >
                                        {code[i] ?? ""}
                                    </div>
                                );
                            })}
                        </div>
                        <input
                            type="text"
                            value={code}
                            onChange={(e) => setCode(e.target.value.replace(/\D/g, "").slice(0, 6))}
                            aria-label={t["account.auth.forgot.code.placeholder"]}
                            className="absolute inset-0 w-full h-full opacity-0 cursor-text outline-none"
                            maxLength={6}
                            inputMode="numeric"
                            autoComplete="one-time-code"
                            required
                        />
                    </div>
                    <PasswordInput
                        value={newPassword}
                        onChange={(e) => setNewPassword(e.target.value)}
                        onBlur={() => setPasswordTouched(true)}
                        placeholder={t["account.auth.forgot.password.placeholder"]}
                        required
                    />
                    {passwordTouched && newPassword.length > 0 && !isValid && (
                        <PasswordChecklist checks={checks} translations={t}/>
                    )}
                    <PasswordInput
                        value={confirmPassword}
                        onChange={(e) => setConfirmPassword(e.target.value)}
                        placeholder={t["account.auth.forgot.password.confirm.placeholder"]}
                        required
                    />
                    {passwordsMismatch && (
                        <p className="text-[12px] text-red-500 mt-[-8px]">
                            {t["account.auth.forgot.error.mismatch"]}
                        </p>
                    )}
                </div>
                <Button
                    type="submit"
                    text={t["account.auth.forgot.button.reset"]}
                    variant="colored"
                    className="w-full"
                    disabled={loading || code.length < 6 || !isValid || newPassword !== confirmPassword}
                />
                <button
                    type="button"
                    onClick={handleResend}
                    disabled={countdown > 0 || resending}
                    className="text-[14px] text-center transition-colors duration-200 disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer text-[#A0A0A0] hover:text-white"
                >
                    {countdown > 0
                        ? t["account.auth.verify.resend.countdown"].replace("{n}", String(countdown))
                        : t["account.auth.verify.resend"]}
                </button>
                <p className="text-[12px] text-[#606060] text-center leading-[16px]">
                    {t["account.auth.forgot.hint.noCode"]}
                </p>
                {error && (
                    <div className="text-red-500 text-sm mt-2 text-center">
                        {error}
                    </div>
                )}
                <button
                    type="button"
                    onClick={onBack}
                    className="text-[14px] text-center text-[#A0A0A0] hover:text-white transition-colors duration-200 cursor-pointer"
                >
                    {t["account.auth.forgot.back"]}
                </button>
            </form>
        );
    }

    // Step 1 — email input
    return (
        <form
            className="text-white flex flex-col gap-4 sm:gap-6 w-full max-w-[360px]"
            onSubmit={handleSendCode}
        >
            <p className="text-[14px] text-[#A0A0A0]">
                {t["account.auth.forgot.description"]}
            </p>
            <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder={t["account.auth.placeholder.email"]}
                className="w-full px-2.5 py-2 sm:py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-[14px] sm:text-base outline-none"
                required
            />
            <Button
                type="submit"
                text={t["account.auth.forgot.button.send"]}
                variant="colored"
                className="w-full"
                disabled={loading}
            />
            {error && (
                <div className="text-red-500 text-sm mt-2 text-center">
                    {error}
                </div>
            )}
            <button
                type="button"
                onClick={onBack}
                className="text-[14px] text-center text-[#A0A0A0] hover:text-white transition-colors duration-200 cursor-pointer"
            >
                {t["account.auth.forgot.back"]}
            </button>
        </form>
    );
};
