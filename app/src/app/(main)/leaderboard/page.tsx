import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {LeaderboardPage} from "@/views";
import {useLeaderboard, useProfile, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageLeaderboard = observer(() => {
    const navigate = useNavigate();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();
    const {fetchLeaderboard, fetchLeagues, fetchMiniCard, reset} = useLeaderboard();

    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        await setLang(profile.nativeLanguage);
        await fetchMiniCard();
        await fetchLeaderboard();
        await fetchLeagues();
    };

    useEffect(() => {
        init().then();
        return () => {
            reset();
        };
    }, []);

    return <LeaderboardPage/>;
});

export default PageLeaderboard;
