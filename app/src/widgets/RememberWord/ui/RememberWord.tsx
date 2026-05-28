import {type FC, useCallback, useEffect, useRef, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import type {IStudyScreenRememberWord, IStudyWord} from "@/entities/stores";
import {CloseIcon, ListenIcon, MoveLeftIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {useAllStore, useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {playInlineAudio} from "@/shared/utils/sound";
import {apiService} from "@/shared/api";
 
interface IScreenProps {
    props: IStudyScreenRememberWord;
    onClose: ()=> void;
    mainStore: "studyStore" | "studyRepeatStore";
}
 
export const RememberWord: FC<IScreenProps> = ({props, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const {newScreen} = useAllStore(mainStore);
    const {errorWrapper, handlerError} = useErrors();
    const [currentWords, setCurrentWords] = useState<IStudyWord[]>([...props.words]);
    const [currentIndex, setCurrentIndex] = useState(0);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const submittingRef = useRef(false);
    const currentWord = currentWords[currentIndex];

    const handleNext = useCallback(async () => {
        if (submittingRef.current) return;
        submittingRef.current = true;
        setIsSubmitting(true);
        try {
            await errorWrapper(()=> (
                apiService.study.checkRememberWord(currentWords[currentIndex].wordId)
            ), "RememberWord_check");

            if (currentIndex < currentWords.length - 1) {
                setCurrentIndex(prev => prev + 1);
            }
        } finally {
            submittingRef.current = false;
            setIsSubmitting(false);
        }
    }, [currentIndex, currentWords, errorWrapper]);
 
    const handleBack = useCallback(() => {
        setCurrentIndex(prevState => prevState - 1)
    }, []);
 
    const handleClose = useCallback(() => {
        onClose();
    }, [onClose]);
 
    const continueLesson = async () => {
        if (submittingRef.current) return;
        submittingRef.current = true;
        setIsSubmitting(true);
        try {
            await errorWrapper(()=> (
                apiService.study.checkRememberWord(currentWords[currentIndex].wordId)
            ), "RememberWord_check");

            await errorWrapper(()=> (
                newScreen()
            ), "RememberWord_newScreen");
        } finally {
            submittingRef.current = false;
            setIsSubmitting(false);
        }
    };
 

const handlePass = useCallback(async () => {
    if (submittingRef.current) return;
    submittingRef.current = true;
    setIsSubmitting(true);
    try {
        const wordIdToPass = currentWords[currentIndex].wordId;
        const wasLastWord = currentIndex === currentWords.length - 1;

        await errorWrapper(()=> (
            apiService.study.checkRememberWord(wordIdToPass)
        ), "RememberWord_check");

        setCurrentWords(prev => {
            const newWords = [...prev];
            const [movedWord] = newWords.splice(currentIndex, 1);
            return [...newWords, movedWord];
        });
        if (wasLastWord && currentWords.length > 1) {
            setCurrentIndex(Math.max(0, currentWords.length - 2));
        }
    } finally {
        submittingRef.current = false;
        setIsSubmitting(false);
    }
}, [currentIndex, currentWords, errorWrapper]);
 
    useEffect(()=> {
        return handlerError((error)=> {
            navigate(error.status === "403"? NAVIGATION.AUTH: NAVIGATION.ERROR)
        }, ["RememberWord_check", "RememberWord_newScreen"]);
    }, [handlerError, navigate]);
 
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
                    current={currentIndex}
                    total={currentWords.length}
                />
            </div>

<<<<<<< HEAD
<<<<<<< HEAD
            <div className="mt-[20px] flex-1 flex flex-col items-center justify-center gap-[20px] sm:gap-[30px]">
                <span className="text-[#d1d1d1] text-[18px] leading-[1.2]">
=======
            <div className="mt-[20px] flex-1 flex flex-col items-center justify-center gap-4">
                <span className="text-[#d1d1d1] text-[16px] leading-[1.2]">
>>>>>>> fix: unify exercise frame heights and resize cards
=======
            <div className="mt-[20px] flex-1 flex flex-col items-center justify-center gap-[20px] sm:gap-[30px]">
                <span className="text-[#d1d1d1] text-[18px] leading-[1.2]">
>>>>>>> fix: standardize exercise titles and content gaps
                    {translation["widget.RememberWord.title"]}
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
                    <button onClick={handlePass}
                            disabled={isSubmitting}
                            className={"w-full lg:w-[306px] h-[40px] flex justify-center items-center border border-[#D1D1D1] rounded-[10px] cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"}>
                        {translation["widget.RememberWord.button.showLater"]}
                    </button>
                    {currentIndex === currentWords.length - 1
                        ? (
                            <button
                                onClick={continueLesson}
                                disabled={isSubmitting}
                                className={"w-full lg:w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047] disabled:opacity-50 disabled:cursor-not-allowed"}
                            >
                                {translation["widget.RememberWord.button.startTraining"]}
                            </button>
                        )
                        : (
                            <button
                                onClick={handleNext}
                                disabled={isSubmitting}
                                className={"w-full lg:w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047] disabled:opacity-50 disabled:cursor-not-allowed"}
                            >
                                {translation["widget.RememberWord.button.remember"]}
                            </button>
                        )}
                </div>
            </div>
        </div>
    );
};