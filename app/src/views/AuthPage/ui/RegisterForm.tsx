import {type FC, type FormEvent, useState} from "react";
import {Link, useNavigate} from "react-router-dom";
import {LEGAL_DOCUMENT_VERSION, NAVIGATION} from "@/const";
import {apiService} from "@/shared/api";
import {useProfile, usePasswordValidation} from "@/shared/hooks";
import {Button, CustomSelect, PasswordInput, PasswordChecklist, LangOption} from "@/shared/ui";
import {FlagRuIcon, FlagGbIcon} from "@/shared/icons";
import {translations} from "../model/translations";
import {isAxiosError} from "axios";
import {VerificationForm} from "./VerificationForm";

interface IProps {
    lang: string;
    onLangChange: (lang: string) => void;
}

export const RegisterForm: FC<IProps> = ({lang, onLangChange}) => {
    const t = translations[lang] ?? translations["ru"];
    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [passwordTouched, setPasswordTouched] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [pendingVerification, setPendingVerification] = useState(false);
    const [agreed, setAgreed] = useState(false);
    const [marketingConsent, setMarketingConsent] = useState(false);
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();
    const {getProfile} = useProfile();
    const {checks, isValid} = usePasswordValidation(password);

    const handleRegister = async (e: FormEvent) => {
        e.preventDefault();
        setLoading(true);
        try {
            setError(null);
            const response = await apiService.auth.register(
                name,
                email,
                password,
                lang,
                agreed,
                LEGAL_DOCUMENT_VERSION,
                marketingConsent
            );
            if (response.ok) {
                setPendingVerification(true);
            } else {
                setError(response?.errorMessage || t["account.auth.error.unexpected"]);
            }
        } catch (error: unknown) {
            console.error({error});
            if (isAxiosError(error) && error.response?.status === 500) {
                setError(t["account.auth.error.email_send"]);
            } else {
                setError(
                    isAxiosError(error)
                        ? error.response?.data.errorMessage
                        : error instanceof Error
                            ? error.message
                            : String(error)
                );
            }
        } finally {
            setLoading(false);
        }
    };

    const handleVerified = async () => {
        const profile = await getProfile();
        if (profile && "userId" in profile) {
            navigate(NAVIGATION.LK);
        } else {
            setError(t["account.auth.error.unexpected"]);
        }
    };

    if (pendingVerification) {
        return <VerificationForm email={email} lang={lang} onVerified={handleVerified}/>;
    }

    return (
        <form
            className="text-white flex flex-col gap-4 sm:gap-6 w-full max-w-[360px]"
            onSubmit={handleRegister}
        >
            <div className="flex flex-col gap-3 sm:gap-4">
                <input
                    type="text"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    placeholder={t["account.auth.placeholder.name"]}
                    className="w-full px-2.5 py-2 sm:py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-[14px] sm:text-base outline-none"
                    required
                />
                <input
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder={t["account.auth.placeholder.email"]}
                    className="w-full px-2.5 py-2 sm:py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-[14px] sm:text-base outline-none"
                    required
                />
                <PasswordInput
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    onBlur={() => setPasswordTouched(true)}
                    placeholder={t["account.auth.placeholder.password"]}
                    required
                />
                {passwordTouched && password.length > 0 && !isValid && (
                    <PasswordChecklist checks={checks} translations={t}/>
                )}
            </div>
            <CustomSelect
                value={lang}
                onChange={onLangChange}
                label={t["account.auth.language.label"]}
                options={[
                    {value: "ru", label: <LangOption flag={<FlagRuIcon/>} text={t["account.auth.language.ru"]}/>},
                    {value: "en", label: <LangOption flag={<FlagGbIcon/>} text={t["account.auth.language.en"]}/>},
                ]}
            />
            <div className="flex flex-col gap-3">
                <label className="flex items-start gap-2.5 cursor-pointer">
                    <input
                        type="checkbox"
                        checked={agreed}
                        onChange={(e) => setAgreed(e.target.checked)}
                        className="mt-0.5 w-4 h-4 rounded-[4px] border border-[#656565] bg-transparent cursor-pointer accent-[#F96443] flex-shrink-0"
                    />
                    <span className="text-[12px] text-[#A5A5A5] leading-[16px]">
                        {t["account.auth.checkbox.agreePrefix"]}{" "}
                        <Link
                            to={NAVIGATION.PRIVACY_POLICY}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="text-[#F96443] hover:underline"
                            onClick={(e) => e.stopPropagation()}
                        >
                            {t["account.auth.checkbox.privacyPolicy"]}
                        </Link>{" "}
                        {t["account.auth.checkbox.and"]}{" "}
                        <Link
                            to={NAVIGATION.TERMS}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="text-[#F96443] hover:underline"
                            onClick={(e) => e.stopPropagation()}
                        >
                            {t["account.auth.checkbox.terms"]}
                        </Link>
                    </span>
                </label>
                <label className="flex items-start gap-2.5 cursor-pointer">
                    <input
                        type="checkbox"
                        checked={marketingConsent}
                        onChange={(e) => setMarketingConsent(e.target.checked)}
                        className="mt-0.5 w-4 h-4 rounded-[4px] border border-[#656565] bg-transparent cursor-pointer accent-[#F96443] flex-shrink-0"
                    />
                    <span className="text-[12px] text-[#A5A5A5] leading-[16px]">
                        {t["account.auth.checkbox.marketingConsent"]}
                    </span>
                </label>
            </div>
            <Button
                type={"submit"}
                text={t["account.auth.button.register"]}
                variant={"colored"}
                className={"w-full"}
                disabled={!agreed || !isValid}
                loading={loading}
            />
            {error && (
                <div className="text-red-500 text-sm mt-2 text-center">
                    {error}
                </div>
            )}
        </form>
    );
};
