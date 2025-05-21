import {type FC, useEffect} from "react";
import {observer} from "mobx-react-lite";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {
    Header,
    AddWordStudy,
    RememberWord,
    ChooseAnswerOption,
    SpellingInput,
    ListenWord,
    MakingPairs,
    Result
} from "@/widgets";
import {WrapperExercise} from "@/shared/ui";
import {useStudy} from "@/shared/hooks";


export const StudyPage: FC = observer(() => {
    const {screen} = useStudy();
    const navigate = useNavigate();
    useEffect(() => {
        if (!screen) return;
        if (screen.screenType == "main") {
            navigate(NAVIGATION.LK);
        }
    }, [screen, navigate]);
    return (
        <div className={"w-full h-full"}>
            <div className={"w-full pt-[20px] mb-[20px]"}>
                <Header/>
            </div>
            <WrapperExercise>
                {screen?.screenType === "add_word" && (<AddWordStudy props={screen}/>)}
                {screen?.screenType === "remember_word" && (<RememberWord props={screen}/>)}
                {screen?.screenType === "choose_answer" && (<ChooseAnswerOption props={screen}/>)}
                {screen?.screenType === "spelling_input" && (<SpellingInput props={screen}/>)}
                {screen?.screenType === "listen_word" && (<ListenWord props={screen}/>)}
                {screen?.screenType === "make_pairs" && (<MakingPairs props={screen}/>)}
                {screen?.screenType === "result" && (<Result props={screen}/>)}
            </WrapperExercise>
        </div>
    );
});