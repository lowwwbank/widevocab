import {useEffect} from "react";
import {useLocation, useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {defaultLang} from "../model/const";
import {translations} from "../model/translations";


export const AuthPage = () => {
    const browserLang = navigator.language.split("-")[0];
    const currentLang = translations[browserLang] ? browserLang : defaultLang;
    const t = translations[currentLang];
    const location = useLocation();
    const navigate = useNavigate();

    useEffect(() => {
        if (location.pathname === NAVIGATION.AUTH) {
            navigate(NAVIGATION.LOGIN, {replace: true});
        }
    }, [location.pathname, navigate]);
    return (
        <article className="w-full min-[800px] h-[100vh] flex justify-center items-center">
            <div className="bg-[#292929]/50 min-h-[730px] w-[440px] rounded-[20px] p-[40px]">
                <div className="mb-[30px]">
                    <div className="text-[20px] text-[#FFFFFF] leading-[0.9]">
                        {t["account.auth.title"]}
                    </div>
                </div>
                <div>
                </div>
            </div>
        </article>
    );
};