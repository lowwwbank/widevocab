import {useEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {StudyPage} from "@/views";
import {EmptyStudyScreen, LoadingStudy} from "@/widgets";
import {useProfile, useStudy, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageStudy = observer(() => {
    const navigate = useNavigate();
    const {getScreen, screen, forgetScreen} = useStudy();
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
        return <EmptyStudyScreen variant="study" />;
    }

    return (
        <>
            <LoadingStudy/>
            <StudyPage/>
        </>
    );
});
export default PageStudy;
