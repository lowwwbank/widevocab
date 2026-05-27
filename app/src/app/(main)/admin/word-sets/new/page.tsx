import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {AdminWordSetFormPage} from "@/views";
import {useProfile, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const PageAdminWordSetNew = observer(() => {
    const navigate = useNavigate();
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();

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
    };

    useEffect(() => {
        init().then();
    }, []);

    return <AdminWordSetFormPage mode="create"/>;
});

export default PageAdminWordSetNew;
