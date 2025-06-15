import {useEffect} from "react";
import {observer} from "mobx-react-lite";
import {RepeatWordsPage} from "@/views";
import {LoadingRepeat} from "@/widgets";
import {useProfile, useRepeatStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageRepeatWords = observer(() => {
    const {getScreen, screen, forgetScreen} = useRepeatStudy();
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
            window.location.pathname = NAVIGATION.LK;
            forgetScreen();
        }
    }, [screen]);

    useEffect(() => {
        init().then();
    }, [profile]);
    return (
        <>
            <LoadingRepeat/>
            <RepeatWordsPage/>
        </>
    );
});

export default PageRepeatWords;