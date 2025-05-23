import {type FC, useCallback, useEffect} from "react";
import {observer} from "mobx-react-lite";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {WrapperExercise} from "@/shared/ui";
import {useRepeatStudy} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import {
    Header,
    ChooseAnswerOption,
    SpellingInput,
    ListenWord,
    MakingPairs,
    Result
} from "@/widgets";


export const RepeatWordsPage: FC = observer(() => {
    const {screen} = useRepeatStudy();
    const navigate = useNavigate();

    useEffect(() => {
        if (!screen) return;
        if (screen.screenType == "main") {
            navigate(NAVIGATION.LK);
        }
    }, [screen, navigate]);

    const checkChooseAnswer = useCallback((word: string, selected: string) => (
        apiService.studyRepeatService.checkChooseAnswer(word, selected)
    ), []);

    const checkSpellingInput = useCallback((word: string, currentInput: string, nextLetter: string) => (
        apiService.studyRepeatService.checkSpellingInput(
            word,
            currentInput,
            nextLetter
        )
    ), []);

    const checkListenWord = useCallback((audioId: string, text: string) => (
        apiService.studyRepeatService.checkListenWord(audioId, text)
    ), []);

    const checkMakePairs = useCallback((word: string, translation: string) => (
        apiService.studyRepeatService.checkMakePairs(word, translation)
    ), []);
    const handleClose = useCallback(() => {

    }, []);

    return (
        <div className={"w-full h-full"}>
            <div className={"w-full pt-[20px] mb-[20px]"}>
                <Header/>
            </div>
            <WrapperExercise>
                {screen?.screenType === "choose_answer" && (<ChooseAnswerOption props={screen} checkAnswer={checkChooseAnswer} onClose={handleClose}/>)}
                {screen?.screenType === "spelling_input" && (<SpellingInput props={screen} checkAnswer={checkSpellingInput} onClose={handleClose}/>)}
                {screen?.screenType === "listen_word" && (<ListenWord props={screen} checkAnswer={checkListenWord} onClose={handleClose}/>)}
                {screen?.screenType === "make_pairs" && (<MakingPairs props={screen} checkAnswer={checkMakePairs} onClose={handleClose}/>)}
                {screen?.screenType === "result" && (<Result props={screen}/>)}
            </WrapperExercise>
        </div>
    );
});