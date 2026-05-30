import {cn} from "@heroui/react";
import {type FC, useCallback, useEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import type {IStudyScreenChooseAnswer} from "@/entities/stores";
import {CloseIcon, ListenIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {playInlineAudio} from "@/shared/utils/sound";
import {useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {useAllStore} from "@/shared/hooks/useAllStore.ts";

interface IScreenProps {
    props: IStudyScreenChooseAnswer;
    checkAnswer: (wordId: number, selected: string) => Promise<{ correctAnswer: string }>;
    onClose: () => void;
    mainStore: "studyStore" | "studyRepeatStore";
}

export const ChooseAnswerOption: FC<IScreenProps> = ({props, checkAnswer, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const {errorWrapper, handlerError} = useErrors();
    const {newScreen} = useAllStore(mainStore);
    const [currentIndexWord, setCurrentIndexWord] = useState(0);
    const [words, setWords] = useState([...props.words]);
    const currentWord = words[currentIndexWord];
    const [selectedOption, setSelectedOption] = useState<string | null>(null);
    const [correctAnswer, setCorrectAnswer] = useState<string | null>(null);

    const resetState = useCallback(() => {
        setSelectedOption(null);
        setCorrectAnswer(null);
        setCurrentIndexWord(0);
    }, []);

    useEffect(() => {
        resetState();
        setWords([...props.words])
    }, [props.words]);

    const handleClose = useCallback(() => {
        onClose();
    }, [onClose]);

    const handleAnswer = useCallback(async (selected: string) => {
        if (selectedOption) return;
        setSelectedOption(selected);


        const data = await errorWrapper(() => (
            checkAnswer(currentWord.wordId, selected)
        ), "chooseAnswer_checkAnswer");
        if (!data) return;
        setCorrectAnswer(data.correctAnswer);

        setTimeout(() => {
            setSelectedOption(null);
            setCorrectAnswer(null);
            if (selected === data.correctAnswer) {
                if (currentIndexWord === words.length - 1) {
                    newScreen();
                } else {
                    setCurrentIndexWord(prev => prev + 1);
                }
            } else {
                setWords(prevWords => {
                    const newWords = [...prevWords];
                    const [movedWord] = newWords.splice(currentIndexWord, 1);
                    return [...newWords, movedWord];
                });
            }
        }, 1000);
    }, [currentIndexWord, words, selectedOption, currentWord]);

    useEffect(() => {
        return handlerError((error)=> {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                navigate(NAVIGATION.ERROR);
            }
        }, ["chooseAnswer_checkAnswer", "chooseAnswer_newScreen"]);
    }, []);
    return (
        <div className="pt-[45px] sm:pt-[20px] pb-[30px] flex-1 flex flex-col">
            <button
                className="absolute right-[15px] sm:right-[25px] top-[15px] sm:top-[25px] p-2 cursor-pointer"
                onClick={handleClose}
                aria-label="Close"
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>

            <div className={"mt-[20px] w-[90%] sm:w-[80%] md:w-[70%] mx-auto"}>
                <ProgressBar
                    current={currentIndexWord}
                    total={words.length}
                />
            </div>

            <div className="mt-[20px] flex-1 flex flex-col items-center justify-center gap-[20px] sm:gap-[30px]">
                <span className="text-[#d1d1d1] text-[18px] leading-[1.2]">
                    {selectedOption && correctAnswer
                        ? selectedOption === correctAnswer
                            ? (<span className={"text-[#43A047]"}>{translation["common.correct"]}</span>)
                            : (<span className={"text-[#FF6F61]"}>{translation["common.error"]}</span>)
                        : translation["widget.ChooseAnswerOption.title"]
                    }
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
                        </div>
                    </div>
                </div>

                <div className="flex flex-wrap justify-center w-[90%] sm:w-[80%] md:w-[70%] text-[16px] leading-[1.2] text-white gap-[10px] sm:gap-[20px]">
                    {currentWord.options.map((item, index) => (
                        <button
                            onClick={() => handleAnswer(item)}
                            key={index}
                            className={cn(
                                "w-[calc(50%-5px)] sm:w-[143px] min-h-[80px] sm:min-h-[100px] px-2 sm:px-3 cursor-pointer rounded-[10px] flex justify-center items-center text-center whitespace-normal break-words leading-[1.15] border duration-300 transition-colors active:scale-95",
                                !selectedOption && "border-[#D1D1D1] hover:bg-[#d1d1d1]/5",
                                selectedOption && correctAnswer && item === correctAnswer && "bg-[#43A047] border-[#43A047]",
                                selectedOption && correctAnswer && item === selectedOption && item !== correctAnswer && "bg-[#FF6F61] border-[#FF6F61]",
                                selectedOption && correctAnswer && item !== selectedOption && item !== correctAnswer && "border-[#D1D1D1]",
                                selectedOption && !correctAnswer && item === selectedOption && "border-[#d1d1d1] bg-[#d1d1d1]/10",
                                selectedOption && !correctAnswer && item !== selectedOption && "border-[#D1D1D1]"
                            )}
                            disabled={!!selectedOption}
                        >
                            {item}
                        </button>
                    ))}
                </div>
            </div>
        </div>
    );
}