import {type FC, useState, useCallback, useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import type {IStudyScreenAddWord, IStudyWord} from "@/entities/stores";
import {replacePlaceholders} from "@/shared/utils/template";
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

export const AddWordStudy: FC<IScreenProps> = ({props, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const {errorWrapper, handlerError} = useErrors();
    const {newScreen} = useAllStore(mainStore);
    const [addWord, setAddWord] = useState<IStudyWord[]>([]);
    const [totalWords, setTotalWords] = useState([...props.words]);
    const [currentIndex, setCurrentIndex] = useState(0);
    const currentWord = totalWords[currentIndex];
    const {requiredWordsCount} = props;


    const getNewWords = async () => {
        const response = await errorWrapper(() => (
            apiService.study.getNextAddWordList()
        ), "screen_addWordStudy_getNewWords");
        if (response) {
            setTotalWords((prevState) => [...prevState, ...response]);
        }
    }
    useEffect(() => {
        if (currentIndex + 4 >= totalWords.length) {
            getNewWords().then();
        }
    }, [currentIndex]);

    const handleNext = useCallback(() => {
        if (currentIndex < totalWords.length - 1) {
            setCurrentIndex(prev => prev + 1);
            setAddWord(prev => [...prev, totalWords[currentIndex]])
        }
    }, [currentIndex]);

    const handleSkip = useCallback(() => {
        if (currentIndex < totalWords.length - 1) {
            setCurrentIndex(prev => prev + 1);
        }
    }, [currentIndex]);

    const resetState = useCallback(() => {
        setAddWord([]);
        setCurrentIndex(0);
    }, []);

    useEffect(() => {
        resetState();
        setTotalWords([...props.words]);
    }, [props.words]);

    const sendAddWord = useCallback(async () => {
        const words = [...addWord, totalWords[currentIndex]];
        await errorWrapper(() => (
            apiService.study.addSelectedWords(
                words
            )
        ), "screen_addWordStudy_addWord");
        await errorWrapper(() => (
            newScreen()
        ), "screen_addWordStudy_nextScreen");
        resetState();
    }, [addWord]);


    const handleBack = useCallback(() => {
        setCurrentIndex(prevState => prevState - 1)
        const wordWasAdded = addWord.some(word => 
            word.word === totalWords[currentIndex - 1].word);
        if (wordWasAdded) {
            setAddWord(prevWords => prevWords.slice(0, -1));
        }
    }, [currentIndex, addWord])
    
    const handleClose = useCallback(async () => {
        onClose();
        navigate(NAVIGATION.LK);
    }, [navigate]);

    useEffect(() => {
        return handlerError((error) => {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                navigate(NAVIGATION.ERROR);
            }
        }, ["screen_addWordStudy_getNewWords", "screen_addWordStudy_addWord", "screen_addWordStudy_nextScreen"]);
    }, []);
    return (
        <div className="pt-[45px] sm:pt-[20px] pb-[30px]">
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
                    total={requiredWordsCount}
                />
            </div>

            <div className="mt-[20px] flex flex-col items-center gap-4">
                <span className="text-[#d1d1d1] text-[16px] leading-[1.2]">
                    {replacePlaceholders(translation["widget.AddWordStudy.title"], {count: requiredWordsCount})}
                </span>
                <div className="w-[90%] sm:w-[80%] md:w-[70%] h-[280px] sm:h-[340px] md:h-[376px] bg-[#3f3f3f] rounded-[12px] sm:rounded-[20px] flex items-center justify-center">
                    <div className="flex flex-col items-center gap-2.5">
                        <button
                            onClick={() => playInlineAudio(currentWord.audio, currentWord.word, profile?.studyLanguage ?? "en")}
                            className="pl-[3px] w-[41px] h-[41px] flex items-center justify-center bg-[#515151] rounded-full cursor-pointer hover:bg-[#7C7C7C] "
                            aria-label="Play pronunciation"
                        >
                            <ListenIcon className={"text-white"} width={21} height={17}/>
                        </button>
                        <div className="flex flex-col items-center gap-[7px]">
                            <span className="text-white text-lg">{currentWord.word}</span>
                            <span className="text-white text-lg">{currentWord.translation}</span>
                        </div>
                    </div>
                </div>

                <div className="flex gap-[20px] flex-col sm:flex-row justify-between w-[90%] sm:w-[80%] md:w-[70%] mt-4 text-[16px] leading-[1] text-white">
                    <button
                        onClick={handleSkip}
                        className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center border border-[#D1D1D1] rounded-[10px] cursor-pointer"}
                    >
                        {translation["widget.AddWordStudy.button.pass"]}
                    </button>
                    {(addWord.length === requiredWordsCount - 1)
                        ? (
                            <button
                                onClick={sendAddWord}
                                className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047]"}
                            >
                                {translation["widget.AddWordStudy.button.study"]}
                            </button>
                        )
                        : (
                            <button
                                onClick={handleNext}
                                className={"w-full sm:w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047]"}
                            >
                                {translation["widget.AddWordStudy.button.addStudy"]}
                            </button>
                        )}
                </div>
            </div>
        </div>
    );
};