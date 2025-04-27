import {FindOrAddWord, Header, HelloUser, LetsGetStarted, PersonalDictionary, WordStudyStatus} from "@/widgets";

export const MainPage = () => {

    return (
        <>
            <Header />
            <HelloUser />
            <div>
                <WordStudyStatus />
                <LetsGetStarted />
            </div>
            <div>
                <FindOrAddWord />
                <PersonalDictionary />
            </div>
        </>
    );
}