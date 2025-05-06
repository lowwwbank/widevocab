import {observer} from "mobx-react-lite";
import {useProfile, useStudyStatus, useTranslate} from "@/shared/hooks";
import {
    FindOrAddWord,
    Header,
    HelloUser,
    LetsGetStarted,
    PersonalDictionary,
    WordStudyStatus
} from "@/widgets";

export const MainPage = observer(() => {
    const {setLang} = useTranslate();
    const {getProfile} = useProfile();
    const {initStatus} = useStudyStatus();
    const init = async () => {
        const profile = await getProfile();
        if (!profile) return;
        await setLang(profile.selectedLang).then();
        await initStatus();
    }
    init().then();
    return (
        <div className={"w-full h-full"}>
            <div className={"w-full pt-[20px] mb-[20px]"}>
                <Header/>
            </div>
            <HelloUser/>
            <div className={"my-[20px] container flex gap-[20px]"}>
                <WordStudyStatus/>
                <LetsGetStarted/>
            </div>
            <div className={"container flex gap-[20px] rounded-[20px] bg-[#292929] min-h-[688px]"}>
                <FindOrAddWord/>
                <PersonalDictionary/>
            </div>
        </div>
    );
});