import {type FC, useCallback, useState} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {ErrorBoundary} from "react-error-boundary";
import {WrapperExercise, WidgetErrorFallback} from "@/shared/ui";
import {useAllStore} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import {NAVIGATION} from "@/const";
import {
    Header,
    AddWordStudy,
    RememberWord,
    ChooseAnswerOption,
    SpellingInput,
    ListenWord,
    MakingPairs,
    Result,
    SessionCloseConfirm
} from "@/widgets";


export const StudyPage: FC = observer(() => {
    const mainStore = "studyStore";
    const {screen} = useAllStore(mainStore);
    const navigate = useNavigate();
    const [isConfirmOpen, setIsConfirmOpen] = useState(false);

    const checkChooseAnswer = useCallback((wordId: number, selected: string) => (
        apiService.study.checkChooseAnswer(wordId, selected)
    ), []);

    const checkSpellingInput = useCallback((wordId: number, text: string, mistakeCount: number) => (
        apiService.study.checkSpellingInput(wordId, text, mistakeCount)
    ), []);

    const checkListenWord = useCallback((wordId: number, text: string) => (
        apiService.study.checkListenWord(wordId, text)
    ), []);

    const checkMakePairs = useCallback((wordId: number, translation: string) => (
        apiService.study.checkMakePairs(wordId, translation)
    ), []);
    const handleClose = useCallback(() => {
        setIsConfirmOpen(true);
    }, []);
    const handleConfirmClose = useCallback(async () => {
        setIsConfirmOpen(false);
        await apiService.study.deleteSession();
        navigate(NAVIGATION.LK);
    }, [navigate]);
    const handleCancelClose = useCallback(() => {
        setIsConfirmOpen(false);
    }, []);

    return (
        <div className={"w-full min-h-[100dvh] flex flex-col"}>
            <div className={"w-full pt-[20px] mb-[20px]"}>
                <Header/>
            </div>
            <div className="container flex-1 flex flex-col justify-center pb-[clamp(1.5rem,5vh,6.25rem)]">
            <WrapperExercise>
                <ErrorBoundary fallbackRender={(fallbackProps) => (
                    <div className="flex-1 flex items-center justify-center p-5">
                        <WidgetErrorFallback {...fallbackProps}/>
                    </div>
                )}>
                {screen?.screenType === "add_word" && (<AddWordStudy props={screen} mainStore={mainStore} onClose={handleClose}/>)}
                {screen?.screenType === "remember_word" && (<RememberWord props={screen} mainStore={mainStore} onClose={handleClose}/>)}
                {screen?.screenType === "choose_answer" && (<ChooseAnswerOption props={screen} mainStore={mainStore} checkAnswer={checkChooseAnswer} onClose={handleClose}/>)}
                {screen?.screenType === "spelling_input" && (<SpellingInput props={screen} mainStore={mainStore} checkAnswer={checkSpellingInput} onClose={handleClose}/>)}
                {screen?.screenType === "listen_word" && (<ListenWord props={screen} mainStore={mainStore} checkAnswer={checkListenWord} onClose={handleClose}/>)}
                {screen?.screenType === "make_pairs" && (<MakingPairs props={screen} mainStore={mainStore} checkAnswer={checkMakePairs} onClose={handleClose}/>)}
                {screen?.screenType === "result" && (<Result props={screen} mainStore={mainStore}/>)}
                </ErrorBoundary>
            </WrapperExercise>
            </div>
            <SessionCloseConfirm
                isOpen={isConfirmOpen}
                onCancel={handleCancelClose}
                onConfirm={handleConfirmClose}
            />
        </div>
    );
});
