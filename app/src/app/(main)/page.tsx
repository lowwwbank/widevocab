import {useEffect} from "react";
import {observer} from "mobx-react-lite";
import {useProfile, useStudyStatus, useTranslate} from "@/shared/hooks";
import {LoadingMainScreen} from "@/widgets";
import {MainPage} from "@/views";

export const PageMain = observer(() => {
    const {setLang} = useTranslate();
    const {getProfile, profile} = useProfile();
    const {initStatus} = useStudyStatus();
    const init = async () => {
        const profile = await getProfile();
        if (!profile) return;
        await setLang(profile.selectedLang).then();
        await initStatus();
    }
    useEffect(() => {
        console.log("PageLKMain init")
        init().then();
    }, [profile]);
    return (
        <>
            <LoadingMainScreen />
            <MainPage/>
        </>
    );
});