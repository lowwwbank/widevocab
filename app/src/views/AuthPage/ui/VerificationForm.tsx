import {type FC, type FormEvent, useEffect, useState} from "react";
import {apiService} from "@/shared/api";
import {Button} from "@/shared/ui";
import {translations} from "../model/translations";
import {isAxiosError} from "axios";

interface IProps {
    email: string;
    lang: string;
    onVerified: () => void;
}

const RESEND_COOLDOWN = 60;

export const VerificationForm: FC<IProps> = ({email, lang, onVerified}) => {
    const t = translations[lang] ?? translations["ru"];
    const [code, setCode] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);
    const [countdown, setCountdown] = useState(RESEND_COOLDOWN);

    useEffect(() => {
        if (countdown <= 0) return;
        const timer = setTimeout(() => setCountdown(c => c - 1), 1000);
        return () => clearTimeout(timer);
    }, [countdown]);

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setError(null);
        setLoading(true);
        try {
            const response = await apiService.auth.verifyCode(email, code, lang);
            if (response.ok) {
                onVerified();
            } else {
                setError(response?.errorMessage || t["account.auth.error.unexpected"]);
            }
        } catch (err: unknown) {
            setError(
                isAxiosError(err)
                    ? err.response?.data?.errorMessage
                    : err instanceof Error
                        ? err.message
                        : String(err)
            );
        } finally {
            setLoading(false);
        }
    };

    const handleResend = async () => {
        if (countdown > 0) return;
        setError(null);
        try {
            await apiService.auth.resendCode(email, lang);
            setCountdown(RESEND_COOLDOWN);
        } catch (err: unknown) {
            setError(
                isAxiosError(err)
                    ? err.response?.data?.errorMessage
                    : t["account.auth.error.unexpected"]
            );
        }
    };

    return (
        <form
            className="text-white flex flex-col gap-4 sm:gap-6 w-full max-w-[360px]"
            onSubmit={handleSubmit}
        >
            <div className="flex flex-col gap-2">
                <p className="text-[14px] text-[#A0A0A0]">
                    {t["account.auth.verify.description"].replace("{email}", email)}
                </p>
            </div>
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
                        aria-label={t["account.auth.verify.placeholder"]}
                        className="absolute inset-0 w-full h-full opacity-0 cursor-text outline-none"
                        maxLength={6}
                        inputMode="numeric"
                        autoComplete="one-time-code"
                        required
                    />
                </div>
            </div>
            <Button
                type="submit"
                text={t["account.auth.verify.button"]}
                variant="colored"
                className="w-full"
                disabled={loading || code.length < 6}
                loading={loading}
            />
            <button
                type="button"
                onClick={handleResend}
                disabled={countdown > 0}
                className="text-[14px] text-center transition-colors duration-200 disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer text-[#A0A0A0] hover:text-white"
            >
                {countdown > 0
                    ? t["account.auth.verify.resend.countdown"].replace("{n}", String(countdown))
                    : t["account.auth.verify.resend"]}
            </button>
            {error && (
                <div className="text-red-500 text-sm mt-2 text-center">
                    {error}
                </div>
            )}
        </form>
    );
};
