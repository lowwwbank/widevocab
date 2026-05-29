import {type FC, useState, useCallback, useEffect, useRef} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {NAVIGATION} from "@/const";
import type {IStudyScreenAddWord, IStudyWord} from "@/entities/stores";
import {replacePlaceholders} from "@/shared/utils/template";
import {tPlural} from "@/shared/utils/plural";
import {useAllStore, useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {CloseIcon, ListenIcon, MoveLeftIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {apiService} from "@/shared/api";
import {playInlineAudio} from "@/shared/utils/sound";

interface IScreenProps {
    props: IStudyScreenAddWord;
    onClose: () => void;
    mainStore: "studyStore" | "studyRepeatStore";
}

const addUniqueWord = (words: IStudyWord[], word: IStudyWord) => (
    words.some((item) => item.wordId === word.wordId) ? words : [...words, word]
);

export const AddWordStudy: FC<IScreenProps> = observer(({props, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation, currentLang} = useTranslate();
    const {profile} = useProfile();
    const {errorWrapper, handlerError} = useErrors();
    const {newScreen} = useAllStore(mainStore);
    const [addWord, setAddWord] = useState<IStudyWord[]>([]);
    const [totalWords, setTotalWords] = useState([...props.words]);
    const [currentIndex, setCurrentIndex] = useState(0);
    const [hasMoreWords, setHasMoreWords] = useState(props.hasMoreWords);
    const [isFetching, setIsFetching] = useState(false);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const submittingRef = useRef(false);
    const currentWord = totalWords[currentIndex];
    const {requiredWordsCount} = props;
    const isLastWord = currentIndex >= totalWords.length - 1;
    const isExhausted = isLastWord && !hasMoreWords;
    const progressTotal = isExhausted ? Math.max(addWord.length, 1) : requiredWordsCount;
    const headingText = isExhausted
        ? replacePlaceholders(translation["widget.AddWordStudy.exhausted.progress"], {
            current: addWord.length,
            total: progressTotal,
        })
        : translation["widget.AddWordStudy.title.heading"];
    const hintText = isExhausted
        ? translation["widget.AddWordStudy.exhausted.description"]
        : tPlural(translation, currentLang, "widget.AddWordStudy.title.hint", requiredWordsCount);

    const getNewWords = useCallback(async () => {
        if (isFetching || !hasMoreWords) return null;
        setIsFetching(true);
        try {
            const response = await errorWrapper(() => (
                apiService.study.getNextAddWordList()
            ), "screen_addWordStudy_getNewWords");
            if (response) {
                setHasMoreWords(response.hasMoreWords);
                setTotalWords((prevState) => [...prevState, ...response.words]);
                return response.words;
            }
        } finally {
            setIsFetching(false);
        }
        return null;
    }, [errorWrapper, hasMoreWords, isFetching]);

    const moveToNextWord = useCallback(async () => {
        if (currentIndex < totalWords.length - 1) {
            setCurrentIndex(prev => prev + 1);
            return;
        }
        if (!hasMoreWords || isFetching) return;

        const newWords = await getNewWords();
        if (newWords?.length) {
            setCurrentIndex(prev => prev + 1);
        }
    }, [currentIndex, getNewWords, hasMoreWords, isFetching, totalWords.length]);

    const handleNext = useCallback(async () => {
        if (submittingRef.current) return;
        if (!currentWord || isFetching) return;
        submittingRef.current = true;
        setIsSubmitting(true);
        try {
            setAddWord(prev => addUniqueWord(prev, currentWord));
            await moveToNextWord();
        } finally {
            submittingRef.current = false;
            setIsSubmitting(false);
        }
    }, [currentWord, isFetching, moveToNextWord]);

    const handleSkip = useCallback(async () => {
        if (submittingRef.current) return;
        if (isFetching) return;
        submittingRef.current = true;
        setIsSubmitting(true);
        try {
            await moveToNextWord();
        } finally {
            submittingRef.current = false;
            setIsSubmitting(false);
        }
    }, [isFetching, moveToNextWord]);

    const resetState = useCallback(() => {
        setAddWord([]);
        setCurrentIndex(0);
        setIsFetching(false);
    }, []);

    useEffect(() => {
        resetState();
        setTotalWords([...props.words]);
        setHasMoreWords(props.hasMoreWords);
    }, [props.hasMoreWords, props.words, resetState]);

    const sendAddWord = useCallback(async (words: IStudyWord[]) => {
        if (submittingRef.current) return;
        if (words.length === 0) return;
        submittingRef.current = true;
        setIsSubmitting(true);
        try {
            await errorWrapper(() => (
                apiService.study.addSelectedWords(
                    words
                )
            ), "screen_addWordStudy_addWord");
            await errorWrapper(() => (
                newScreen()
            ), "screen_addWordStudy_nextScreen");
            resetState();
        } finally {
            submittingRef.current = false;
            setIsSubmitting(false);
        }
    }, [errorWrapper, newScreen, resetState]);

    const sendAddWordWithCurrent = useCallback(async () => {
        if (!currentWord) return;
        await sendAddWord(addUniqueWord(addWord, currentWord));
    }, [addWord, currentWord, sendAddWord]);

    const sendSelectedWords = useCallback(async () => {
        await sendAddWord(addWord);
    }, [addWord, sendAddWord]);


    const handleBack = useCallback(() => {
        if (currentIndex === 0) return;
        setCurrentIndex(prevState => prevState - 1);
        const wordWasAdded = addWord.some(w =>
            w.wordId === totalWords[currentIndex - 1].wordId);
        if (wordWasAdded) {
            setAddWord(prevWords => prevWords.slice(0, -1));
        }
    }, [currentIndex, addWord, totalWords]);
    
    const handleClose = useCallback(() => {
        onClose();
    }, [onClose]);

    useEffect(() => {
        return handlerError((error) => {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                navigate(NAVIGATION.ERROR);
            }
        }, ["screen_addWordStudy_getNewWords", "screen_addWordStudy_addWord", "screen_addWordStudy_nextScreen"]);
    }, []);
    if (!currentWord) return null;

    return (
        <div className="pt-[45px] sm:pt-[20px] pb-[30px] flex-1 flex flex-col">
            <button
                className="absolute right-[15px] sm:right-[25px] top-[15px] sm:top-[25px] p-2 cursor-pointer"
                onClick={handleClose}
                aria-label="Close"
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>
            {currentIndex > 0 && (
                <button
                    className={"absolute left-[15px] sm:left-[25px] top-[15px] sm:top-[23px] p-2 cursor-pointer hover:scale-105"}
                    onClick={handleBack}
                    aria-label={"Back"}
                >
                    <MoveLeftIcon className={"text-[#D1D1D1]"}/>
                </button>
            )}


            <div className={"mt-[20px] w-[90%] sm:w-[80%] md:w-[70%] mx-auto"}>
                <ProgressBar
                    current={addWord.length}
                    total={progressTotal}
                />
            </div>

            <div className="mt-[20px] flex-1 flex flex-col items-center justify-center gap-[20px] sm:gap-[30px]">
                <span className="text-[#d1d1d1] text-[18px] leading-[1.2]">
                    {headingText}
                </span>
                <span className="w-[90%] sm:w-[80%] md:w-[70%] text-center text-[#A5A5A5] text-[14px] leading-[1.4]">
                    {hintText}
                </span>
                <div className="w-[90%] sm:w-[80%] md:w-[70%] h-[200px] sm:h-[240px] md:h-[280px] lg:h-[376px] bg-[#3f3f3f] rounded-[12px] sm:rounded-[20px] flex items-center justify-center">
                    <div className="flex flex-col items-center gap-2.5">
                        <button
                            onClick={() => playInlineAudio(currentWord.audio, currentWord.word, profile?.studyLanguage ?? "en")}
                            className="pl-[3px] w-[44px] h-[44px] sm:w-[48px] sm:h-[48px] md:w-[52px] md:h-[52px] lg:w-[60px] lg:h-[60px] flex items-center justify-center bg-[#515151] rounded-full cursor-pointer hover:bg-[#7C7C7C]"
                            aria-label="Play pronunciation"
                        >
                            <ListenIcon className={"text-white sm:w-[24px] sm:h-[20px] md:w-[26px] md:h-[21px] lg:w-[30px] lg:h-[24px]"} width={22} height={18}/>
                        </button>
                        <div className="flex flex-col items-center gap-[7px]">
                            <span className="text-white text-[22px] sm:text-[26px] md:text-[30px] lg:text-[36px] lg:font-medium">{currentWord.word}</span>
                            <span className="text-white text-[16px] sm:text-[18px] md:text-[20px] lg:text-[24px]">{currentWord.translation}</span>
                        </div>
                    </div>
                </div>

                <div className="flex gap-[20px] flex-col sm:flex-row justify-between w-[90%] sm:w-[80%] md:w-[70%] text-[16px] leading-[1] text-white">
                    {isExhausted
                        ? (
                            <>
                                <button
                                    onClick={sendSelectedWords}
                                    disabled={addWord.length === 0 || isSubmitting}
                                    className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center border border-[#D1D1D1] rounded-[10px] cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"}
                                >
                                    {translation["widget.AddWordStudy.button.studySelected"]}
                                </button>
                                <button
                                    onClick={sendAddWordWithCurrent}
                                    disabled={isSubmitting}
                                    className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047] disabled:opacity-50 disabled:cursor-not-allowed"}
                                >
                                    {translation["widget.AddWordStudy.button.addAndStudy"]}
                                </button>
                            </>
                        )
                        : (
                            <>
                                <button
                                    onClick={handleSkip}
                                    disabled={isFetching || isSubmitting}
                                    className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center border border-[#D1D1D1] rounded-[10px] cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"}
                                >
                                    {translation["widget.AddWordStudy.button.pass"]}
                                </button>
                                {(addWord.length === requiredWordsCount - 1)
                                    ? (
                                        <button
                                            onClick={sendAddWordWithCurrent}
                                            disabled={isFetching || isSubmitting}
                                            className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047] disabled:opacity-50 disabled:cursor-not-allowed"}
                                        >
                                            {translation["widget.AddWordStudy.button.study"]}
                                        </button>
                                    )
                                    : (
                                        <button
                                            onClick={handleNext}
                                            disabled={isFetching || isSubmitting}
                                            className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047] disabled:opacity-50 disabled:cursor-not-allowed"}
                                        >
                                            {translation["widget.AddWordStudy.button.addStudy"]}
                                        </button>
                                    )}
                            </>
                        )}
                </div>
            </div>
        </div>
    );
});
