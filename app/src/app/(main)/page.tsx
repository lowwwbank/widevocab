import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {useDictionary, useProfile, useStudyStatus, useTranslate} from "@/shared/hooks";
import {LoadingMainScreen} from "@/widgets";
import {MainLKPage} from "@/views";
import {NAVIGATION} from "@/const";

const PageLKMain = observer(() => {
    const navigate = useNavigate();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();
    const {initStatus} = useStudyStatus();
    const {updateDictionaryWords} = useDictionary();
    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        await setLang(profile.nativeLanguage).then();
        await initStatus();
        await updateDictionaryWords();
    }
    useEffect(() => {
        init().then();
    }, []);
    return (
        <>
            <LoadingMainScreen />
            <MainLKPage/>
        </>
    );
});

export default PageLKMain;