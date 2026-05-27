import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {useDictionary, useLeaderboard, useProfile, useStudyStatus, useTranslate} from "@/shared/hooks";
import {LoadingMainScreen} from "@/widgets";
import {MainLKPage} from "@/views";
import {NAVIGATION} from "@/const";

const PageLKMain = observer(() => {
    const navigate = useNavigate();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();
    const {getStatus} = useStudyStatus();
    const {updateDictionaryWords} = useDictionary();
    const {fetchMiniCard, fetchLeagues} = useLeaderboard();
    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        await setLang(profile.nativeLanguage).then();
        await getStatus();
        await updateDictionaryWords();
        await fetchMiniCard();
        await fetchLeagues();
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