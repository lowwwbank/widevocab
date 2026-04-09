import {type FC, type FormEvent, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {apiService} from "@/shared/api";
import {useProfile} from "@/shared/hooks";
import {Button} from "@/shared/ui";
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
    const [error, setError] = useState<string | null>(null);
    const [pendingVerification, setPendingVerification] = useState(false);
    const [agreed, setAgreed] = useState(false);
    const navigate = useNavigate();
    const {getProfile} = useProfile();

    const handleRegister = async (e: FormEvent) => {
        e.preventDefault();
        try {
            setError(null);
            const response = await apiService.auth.register(name, email, password, lang);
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
            className="text-white flex flex-col gap-6 w-full max-w-[360px]"
            onSubmit={handleRegister}
        >
            <div className="flex flex-col gap-4">
                <input
                    type="text"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    placeholder={t["account.auth.placeholder.name"]}
                    className="w-full px-2.5 py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-base outline-none"
                    required
                />
                <input
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder={t["account.auth.placeholder.email"]}
                    className="w-full px-2.5 py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-base outline-none"
                    required
                />
                <input
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder={t["account.auth.placeholder.password"]}
                    className="w-full px-2.5 py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-base outline-none"
                    required
                />
            </div>
            <div className="flex flex-col gap-2">
                <label className="text-[12px] text-[#A5A5A5]">
                    {t["account.auth.language.label"]}
                </label>
                <select
                    value={lang}
                    onChange={(e) => onLangChange(e.target.value)}
                    className="w-full px-2.5 py-2.5 rounded-[10px] border border-[#656565] bg-[#292929] text-[14px] text-white outline-none cursor-pointer appearance-none"
                >
                    <option value="ru">🇷🇺 {t["account.auth.language.ru"]}</option>
                    <option value="en">🇬🇧 {t["account.auth.language.en"]}</option>
                </select>
            </div>
            <Button
                type={"submit"}
                text={t["account.auth.button.register"]}
                variant={"colored"}
                className={"w-full"}
                disabled={!agreed}
            />
            <label className="flex items-start gap-2.5 cursor-pointer">
                <input
                    type="checkbox"
                    checked={agreed}
                    onChange={(e) => setAgreed(e.target.checked)}
                    className="mt-0.5 w-4 h-4 rounded-[4px] border border-[#656565] bg-transparent cursor-pointer accent-[#F96443]"
                />
                <span className="text-[12px] text-[#606060] leading-[16px]">
                    {t["account.auth.checkbox.agreeTerms"]}
                </span>
            </label>
            {error && (
                <div className="text-red-500 text-sm mt-2 text-center">
                    {error}
                </div>
            )}
        </form>
    );
};
