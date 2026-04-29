import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {AdminWordSetsPage} from "@/views";
import {useCatalogWordSet, useProfile, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageAdminWordSets = observer(() => {
    const navigate = useNavigate();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();
    const {fetchSets, reset} = useCatalogWordSet();

    const init = async () => {
        const profile = await getProfile();
        if (!profile) {
            navigate(NAVIGATION.AUTH);
            return;
        }
        if (profile.role !== "ADMIN") {
            navigate(NAVIGATION.LK);
            return;
        }
        await setLang(profile.nativeLanguage);
        await fetchSets();
    };

    useEffect(() => {
        init().then();
        return () => {
            reset();
        };
    }, []);

    return <AdminWordSetsPage/>;
});

export default PageAdminWordSets;
