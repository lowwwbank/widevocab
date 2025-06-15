import {useEffect} from "react";
import {observer} from "mobx-react-lite";
import {StudyPage} from "@/views";
import {LoadingStudy} from "@/widgets";
import {useProfile, useStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageStudy = observer(() => {
    const {getScreen, screen, forgetScreen} = useStudy();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();

    const init = async () => {
        const profile = await getProfile();
        if (!profile) return;
        await setLang(profile.selectedLang);
        await getScreen();
    }
    useEffect(() => {
        if (!screen) return;
        if (screen.screenType == "main") {
            window.location.pathname = NAVIGATION.LK;
            forgetScreen();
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