import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {useProfile, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageLeaderboard = observer(() => {
    const navigate = useNavigate();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();

    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        await setLang(profile.nativeLanguage);
    };

    useEffect(() => {
        init().then();
    }, []);

    return null;
});

export default PageLeaderboard;
