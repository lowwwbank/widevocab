import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {StudyPage} from "@/views";
import {LoadingStudy} from "@/widgets";
import {useProfile, useStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

export const PageStudy = observer(() => {
    const navigate = useNavigate();
    const {getScreen, screen} = useStudy();
    const {setLang} = useTranslate();
    const {getProfile, profile} = useProfile();

    const init = async () => {
        const profile = await getProfile();
        if (!profile) return;
        await setLang(profile.selectedLang);
        await getScreen();
    }
    useEffect(() => {
        if (!screen) return;
        if (screen.screenType == "main") {
            navigate(NAVIGATION.LK);
        }
    }, [screen, navigate]);

    useEffect(() => {
        console.log({profile})
        init().then();
    }, []);
    return (
        <>
            <LoadingStudy/>
            <StudyPage/>
        </>
    );
});