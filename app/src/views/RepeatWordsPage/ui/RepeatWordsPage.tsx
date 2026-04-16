import {type FC, useCallback} from "react";
import {observer} from "mobx-react-lite";
import {WrapperExercise} from "@/shared/ui";
import {useAllStore} from "@/shared/hooks";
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
    const mainStore = "studyRepeatStore";
    const {screen} = useAllStore(mainStore);

    const checkChooseAnswer = useCallback((wordId: number, selected: string) => (
        apiService.studyRepeat.checkChooseAnswer(wordId, selected)
    ), []);

    const checkSpellingInput = useCallback((wordId: number, currentInput: string, nextLetter: string) => (
        apiService.studyRepeat.checkSpellingInput(
            wordId,
            currentInput,
            nextLetter
        )
    ), []);

    const checkListenWord = useCallback((wordId: number, text: string) => (
        apiService.studyRepeat.checkListenWord(wordId, text)
    ), []);

    const checkMakePairs = useCallback((wordId: number, translation: string) => (
        apiService.studyRepeat.checkMakePairs(wordId, translation)
    ), []);
    const handleClose = useCallback(async () => {
        await apiService.study.deleteSession();
    }, []);

    return (
        <div className={"w-full min-h-[100dvh] flex flex-col"}>
            <div className={"w-full pt-[20px] mb-[20px]"}>
                <Header/>
            </div>
            <div className="container flex-1 flex flex-col justify-center pb-[clamp(1.5rem,5vh,6.25rem)]">
            <WrapperExercise>
                {screen?.screenType === "choose_answer" && (<ChooseAnswerOption props={screen} mainStore={mainStore} checkAnswer={checkChooseAnswer} onClose={handleClose}/>)}
                {screen?.screenType === "spelling_input" && (<SpellingInput props={screen} mainStore={mainStore} checkAnswer={checkSpellingInput} onClose={handleClose}/>)}
                {screen?.screenType === "listen_word" && (<ListenWord props={screen} mainStore={mainStore} checkAnswer={checkListenWord} onClose={handleClose}/>)}
                {screen?.screenType === "make_pairs" && (<MakingPairs props={screen} mainStore={mainStore} checkAnswer={checkMakePairs} onClose={handleClose}/>)}
                {screen?.screenType === "result" && (<Result props={screen} mainStore={mainStore}/>)}
            </WrapperExercise>
            </div>
        </div>
    );
});
