import {useState, type FormEvent, type FC} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {apiService} from "@/shared/api";
import {useProfile} from "@/shared/hooks";
import {Button} from "@/shared/ui";
import {translations} from "../model/translations.ts";
import {isAxiosError} from "axios";
import {VerificationForm} from "./VerificationForm";

interface IProps {
    lang: string;
    onForgotPassword: () => void;
}

export const LoginForm: FC<IProps> = ({lang, onForgotPassword}) => {
    const t = translations[lang];
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [needsVerification, setNeedsVerification] = useState(false);
    const navigate = useNavigate();
    const {newProfile} = useProfile();

    const handleVerified = async () => {
        const profile = await newProfile();
        if (profile && "userId" in profile) {
            navigate(NAVIGATION.LK);
        } else {
            setError(t["account.auth.error.unexpected"]);
            setNeedsVerification(false);
        }
    };

    const handleLogin = async (e: FormEvent) => {
        e.preventDefault();
        try {
            setError(null);
           const response = await apiService.auth.login(email, password, lang);
           if (response.ok) {
               const profile = await newProfile();
               if (profile && "userId" in profile) {
                   return navigate(NAVIGATION.LK)
               }
               setError(t["account.auth.error.unexpected"])
           } else {
               setError(response?.errorMessage || t["account.auth.error.unexpected"]);
           }

        } catch (error: unknown) {
            console.error(error);
            if (isAxiosError(error) && error.response?.status === 403) {
                try {
                    await apiService.auth.resendCode(email, lang);
                } catch {
                    setError(t["account.auth.error.email_send"]);
                }
                setNeedsVerification(true);
                return;
            }
            setError(
                isAxiosError(error)
                    ? error.response?.data.errorMessage
                    : error instanceof Error
                        ? error.message
                        : String(error)
            );
        }
    };

    if (needsVerification) {
        return <VerificationForm email={email} lang={lang} onVerified={handleVerified} />;
    }

    return (
        <form
            className="text-white flex flex-col gap-4 sm:gap-6 w-full max-w-[360px]"
            onSubmit={handleLogin}
        >
            <div className="flex flex-col gap-3 sm:gap-4">
                <div className="relative">
                    <input
                        type="email"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        placeholder={t["account.auth.placeholder.email"]}
                        className="w-full px-2.5 py-2 sm:py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-[14px] sm:text-base outline-none"
                        required
                    />
                </div>
                <div className="relative">
                    <input
                        type="password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        placeholder={t["account.auth.placeholder.password"]}
                        className="w-full px-2.5 py-2 sm:py-2.5 rounded-[10px] border border-[#656565] bg-transparent text-[14px] sm:text-base outline-none"
                        required
                    />
                </div>
            </div>
            <Button type={"submit"} text={t["account.auth.button.login"]} variant={"colored"} className={"w-full"}/>
            <button
                type="button"
                onClick={onForgotPassword}
                className="text-[14px] text-center text-[#A0A0A0] hover:text-white transition-colors duration-200 cursor-pointer"
            >
                {t["account.auth.forgotPassword"]}
            </button>
            {error && (
                <div className="text-red-500 text-sm mt-2 text-center">
                    {error}
                </div>
            )}
        </form>
    );
};