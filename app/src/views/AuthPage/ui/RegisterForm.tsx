import {type FC, type FormEvent, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {apiService} from "@/shared/api";
import {useProfile} from "@/shared/hooks";
import {Button} from "@/shared/ui";
import {translations} from "../model/translations";
import {isAxiosError} from "axios";

interface IProps {
    lang: string;
}

export const RegisterForm: FC<IProps> = ({lang}) => {
    const t = translations[lang];
    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const navigate = useNavigate();
    const {getProfile} = useProfile();
    const handleLogin = async (e: FormEvent) => {
        e.preventDefault();
        try {
            setError(null);
            const response = await apiService.authService.register(name, email, password, lang);
            console.log({response})
            if (response.ok) {
                const profile = await getProfile();
                if (profile && "userId" in profile) {
                    return navigate(NAVIGATION.LK)
                }
                setError(t["account.auth.error.unexpected"])
            } else {
                setError(response?.errorMessage || t["account.auth.error.unexpected"]);
            }

        } catch (error: unknown) {
            console.error({error});
            setError(
                isAxiosError(error)
                    ? error.response?.data.errorMessage
                    : error instanceof Error
                        ? error.message
                        : String(error)                
            );
        }
    };

    return (
        <form
            className="text-white flex flex-col gap-6 w-full max-w-[360px]"
            onSubmit={handleLogin}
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
            <Button type={"submit"} text={t["account.auth.button.register"]} variant={"colored"} className={"w-full"}/>
            {error && (
                <div className="text-red-500 text-sm mt-2 text-center">
                    {error}
                </div>
            )}
        </form>
    );
};