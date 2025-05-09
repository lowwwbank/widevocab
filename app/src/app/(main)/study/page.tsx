import {useEffect} from "react";
import {observer} from "mobx-react-lite";
import {StudyPage} from "@/views";
import {useProfile, useStudy, useStudyStatus, useTranslate} from "@/shared/hooks";

export const PageStudy = observer(() => {
    const {getScreen} = useStudy();
    const {setLang} = useTranslate();
    const {getProfile, profile} = useProfile();
    const {initStatus} = useStudyStatus();
    const init = async () => {
        const profile = await getProfile();
        if (!profile) return;
        await setLang(profile.selectedLang);
        await initStatus();
        await getScreen();
    }
    useEffect(() => {
        init().then();
    }, [profile]);
    return (
        <StudyPage/>
    );
});