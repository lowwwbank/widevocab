import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {WordSetsPage} from "@/views";
import {useProfile, useTranslate, useWordSets} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageWordSets = observer(() => {
    const navigate = useNavigate();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();
    const {fetchSets, resetCatalog} = useWordSets();

    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        await setLang(profile.nativeLanguage);
        await fetchSets();
    };

    useEffect(() => {
        init().then();
        return () => {
            resetCatalog();
        };
    }, []);

    return <WordSetsPage/>;
});

export default PageWordSets;
