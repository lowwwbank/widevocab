import {type FC, useCallback} from "react";
import {observer} from "mobx-react-lite";
import {WrapperExercise} from "@/shared/ui";
import {useStudy} from "@/shared/hooks";
import {apiService} from "@/shared/api";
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


export const StudyPage: FC = observer(() => {
    const {screen} = useStudy();

    const checkChooseAnswer = useCallback((word: string, selected: string) => (
        apiService.studyService.checkChooseAnswer(word, selected)
    ), []);

    const checkSpellingInput = useCallback((word: string, currentInput: string, nextLetter: string) => (
        apiService.studyService.checkSpellingInput(
            word,
            currentInput,
            nextLetter
        )
    ), []);

    const checkListenWord = useCallback((audioId: string, text: string) => (
        apiService.studyService.checkListenWord(audioId, text)
    ), []);

    const checkMakePairs = useCallback((word: string, translation: string) => (
        apiService.studyService.checkMakePairs(word, translation)
    ), []);
    const handleClose = useCallback(() => {

    }, []);

    return (
        <div className={"w-full h-full"}>
            <div className={"w-full pt-[20px] mb-[20px]"}>
                <Header/>
            </div>
            <WrapperExercise>
                {screen?.screenType === "add_word" && (<AddWordStudy props={screen} onClose={handleClose}/>)}
                {screen?.screenType === "remember_word" && (<RememberWord props={screen} onClose={handleClose}/>)}
                {screen?.screenType === "choose_answer" && (<ChooseAnswerOption props={screen} checkAnswer={checkChooseAnswer} onClose={handleClose}/>)}
                {screen?.screenType === "spelling_input" && (<SpellingInput props={screen} checkAnswer={checkSpellingInput} onClose={handleClose}/>)}
                {screen?.screenType === "listen_word" && (<ListenWord props={screen} checkAnswer={checkListenWord} onClose={handleClose}/>)}
                {screen?.screenType === "make_pairs" && (<MakingPairs props={screen} checkAnswer={checkMakePairs} onClose={handleClose}/>)}
                {screen?.screenType === "result" && (<Result props={screen}/>)}
            </WrapperExercise>
        </div>
    );
});