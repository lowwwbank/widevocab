import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {RepeatWordsPage} from "@/views";
import {LoadingRepeat} from "@/widgets";
import {useProfile, useRepeatStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageRepeatWords = observer(() => {
    const navigate = useNavigate();
    const {getScreen, screen, forgetScreen} = useRepeatStudy();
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
            <LoadingRepeat/>
            <RepeatWordsPage/>
        </>
    );
});

export default PageRepeatWords;