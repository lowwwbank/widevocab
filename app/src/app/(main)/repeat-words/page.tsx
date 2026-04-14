import {useEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {RepeatWordsPage} from "@/views";
import {EmptyStudyScreen, LoadingRepeat} from "@/widgets";
import {useProfile, useRepeatStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageRepeatWords = observer(() => {
    const navigate = useNavigate();
    const {getScreen, screen, forgetScreen} = useRepeatStudy();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();
    const [noWords, setNoWords] = useState(false);

    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        await setLang(profile.nativeLanguage);
        await getScreen();
    }
    useEffect(() => {
        if (!screen) return;
        if (screen.screenType == "main") {
            forgetScreen();
            setNoWords(true);
        }
    }, [screen]);

    useEffect(() => {
        init().then();
    }, []);

    if (noWords) {
        return <EmptyStudyScreen variant="repeat" />;
    }

    return (
        <>
            <LoadingRepeat/>
            <RepeatWordsPage/>
        </>
    );
});

export default PageRepeatWords;
