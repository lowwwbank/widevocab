import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {StudyPage} from "@/views";
import {LoadingStudy} from "@/widgets";
import {useProfile, useStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageStudy = observer(() => {
    const navigate = useNavigate();
    const {getScreen, screen, forgetScreen} = useStudy();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();

    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        await setLang(profile.selectedLang);
        await getScreen();
    }
    useEffect(() => {
        if (!screen) return;
        if (screen.screenType == "main") {
            forgetScreen();
            navigate(NAVIGATION.LK);
        }
    }, [screen]);

    useEffect(() => {
        init().then();
    }, []);
    return (
        <>
            <LoadingStudy/>
            <StudyPage/>
        </>
    );
});
export default PageStudy;