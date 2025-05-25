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
        <div></div>
    );
};