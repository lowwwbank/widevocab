import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {RepeatWordsPage} from "@/views";
import {LoadingRepeat} from "@/widgets";
import {useProfile, useRepeatStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageRepeatWords = observer(() => {
    const navigate = useNavigate();
    const {getScreen, screen} = useRepeatStudy();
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