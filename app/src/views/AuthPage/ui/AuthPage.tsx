import {useEffect, useState} from "react";
import {useLocation, useNavigate} from "react-router-dom";
import {Tab, Tabs} from "@/shared/ui";
import {NAVIGATION} from "@/const";
import {defaultLang} from "../model/const";
import {translations} from "../model/translations";
import {RegisterForm} from "./RegisterForm";
import {LoginForm} from "./LoginForm";
import {ForgotPasswordForm} from "./ForgotPasswordForm";


export const AuthPage = () => {
    const browserLang = navigator.language.split("-")[0];
    // {} — truthy, поэтому проверяем наличие хотя бы одного ключа
    const initialLang = translations[browserLang] && Object.keys(translations[browserLang]).length > 0
        ? browserLang
        : defaultLang;
    const [currentLang, setCurrentLang] = useState<string>(initialLang);
    const t = translations[currentLang];
    const location = useLocation();
    const navigate = useNavigate();
    const [showForgotPassword, setShowForgotPassword] = useState(false);

    useEffect(() => {
        if (location.pathname === NAVIGATION.AUTH) {
            navigate(NAVIGATION.LOGIN, {replace: true});
        }
    }, [location.pathname, navigate]);

    const handleTabSelect = (tab: string) => {
        setShowForgotPassword(false);
        if (tab === "register") {
            navigate(NAVIGATION.REGISTER, {replace: true});
        } else {
            navigate(NAVIGATION.LOGIN, {replace: true});
        }
    };

    const title = showForgotPassword
        ? t["account.auth.forgot.title"]
        : t["account.auth.title"];

    return (
        <article className="w-full min-h-[100dvh] flex justify-center items-center px-4 sm:px-0 py-6 sm:py-0">
            <div className="bg-[#292929]/50 sm:min-h-[730px] w-full sm:w-[440px] rounded-[12px] sm:rounded-[20px] p-5 sm:p-[40px]">
                <div className="mb-5 sm:mb-[30px]">
                    <div className="text-[18px] sm:text-[20px] text-[#FFFFFF] leading-[0.9]">
                        {title}
                    </div>
                </div>
                {showForgotPassword ? (
                    <ForgotPasswordForm
                        lang={currentLang}
                        onBack={() => {
                            setShowForgotPassword(false);
                            navigate(NAVIGATION.LOGIN, {replace: true});
                        }}
                    />
                ) : (
                    <Tabs
                        defaultValue={"login"}
                        onSelect={handleTabSelect}
                    >
                        <Tab
                            key="login"
                            value={t["account.auth.tab.login"]}
                            children={<LoginForm lang={currentLang} onForgotPassword={() => setShowForgotPassword(true)}/>}
                        />
                        <Tab
                            key="register"
                            value={t["account.auth.tab.register"]}
                            children={<RegisterForm lang={currentLang} onLangChange={setCurrentLang}/>}
                        />
                    </Tabs>
                )}
            </div>
        </article>
    );
};