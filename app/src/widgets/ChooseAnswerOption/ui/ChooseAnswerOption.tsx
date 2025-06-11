import {cn} from "@heroui/react";
import {type FC, useCallback, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import type {IStudyScreenChooseAnswer} from "@/entities/stores";
import {CloseIcon, ListenIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {decodeBase64Audio, handlePlaySound} from "@/shared/utils/sound";
import {useStudy, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";

interface IScreenProps {
    props: IStudyScreenChooseAnswer;
    checkAnswer: (word: string, selected: string) => Promise<{ correctAnswer: string }>;
    onClose: ()=> void;
}

export const ChooseAnswerOption: FC<IScreenProps> = ({props, checkAnswer, onClose}) => {
const navigate = useNavigate();
    const {translation} = useTranslate();
    const {newScreen} = useStudy();
    const [currentIndexWord, setCurrentIndexWord] = useState(0);
    const [words, setWords] = useState([...props.words]);
    const currentWord = words[currentIndexWord];
    const [selectedOption, setSelectedOption] = useState<string | null>(null);
    const [correctAnswer, setCorrectAnswer] = useState<string | null>(null);

    const handleClose = useCallback(() => {
        navigate(NAVIGATION.LK);
        onClose();
    }, [navigate]);

    const handleAnswer = useCallback(async (selected: string) => {
        if (selectedOption) return;
        setSelectedOption(selected);
        const data = await checkAnswer(currentWord.word, selected);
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
        }, 2000);
    }, [currentIndexWord, words, selectedOption, currentWord.word, currentWord]);

    const handlePlayAudioSound = useCallback(async () => {
        try {
            const response = await apiService.dictionary.getWordAudio(currentWord.word);
            decodeBase64Audio(response.base64Audio, `audio/${response.format}`)
                .then(audioBuffer => {
                    const audioContext = new AudioContext();
                    const source = audioContext.createBufferSource();
                    source.buffer = audioBuffer;
                    source.connect(audioContext.destination);
                    source.start();
                })
                .catch(console.error);
        } catch (e: unknown) {
            handlePlaySound(currentWord.word, "en");
        }
    }, [currentWord.word]);

    return (
        <div className="pt-[20px] pb-[70px]">
            <button
                className="absolute right-[25px] top-[25px] cursor-pointer"
                onClick={handleClose}
                aria-label="Close"
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>

            <div className={"mt-[20px] w-[70%] mx-auto"}>
                <ProgressBar
                    current={currentIndexWord}
                    total={words.length}
                />
            </div>

            <div className="mt-[20px] flex flex-col items-center gap-[50px]">
                <span className="text-[#d1d1d1] text-[16px] leading-[1.2]">
                    {translation['widget.ChooseAnswerOption.title']}
                </span>
                <div className="w-[70%] h-[376px] bg-[#3f3f3f] rounded-[20px] flex items-center justify-center">
                    <div className="flex flex-col items-center gap-2.5">
                        <button
                            onClick={() => handlePlayAudioSound()}
                            className="pl-[3px] w-[41px] h-[41px] flex items-center justify-center bg-[#515151] rounded-full cursor-pointer hover:bg-[#7C7C7C] "
                            aria-label="Play pronunciation"
                        >
                            <ListenIcon className={"text-white"} width={21} height={17}/>
                        </button>
                        <div className="flex flex-col items-center gap-[7px]">
                            <span className="text-white text-lg">{currentWord.word}</span>
                        </div>
                    </div>
                </div>

                <div className="flex justify-between w-[70%] text-[16px] leading-[1.2] text-white gap-[20px]">
                    {currentWord.options.map((item, index) => (
                        <button
                            onClick={() => handleAnswer(item)}
                            key={index}
                            className={cn(
                                "w-[143px] h-[100px] cursor-pointer rounded-[10px] flex justify-center items-center border duration-300 transition-colors active:scale-95",
                                !selectedOption && "border-[#D1D1D1]",
                                selectedOption && correctAnswer && item === correctAnswer && "bg-[#43A047] border-[#43A047]",
                                selectedOption && correctAnswer && item === selectedOption && item !== correctAnswer && "bg-[#FF6F61] border-[#FF6F61]",
                                selectedOption && correctAnswer && item !== selectedOption && item !== correctAnswer && "border-[#D1D1D1]",
                                selectedOption && !correctAnswer && item === selectedOption && "border-[#3F3F3F]",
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