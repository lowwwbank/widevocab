import {type FC, useState, useCallback, useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import type {IStudyScreenAddWord, IStudyWord} from "@/entities/stores";
import {replacePlaceholders} from "@/shared/utils/template";
import {useStudy, useTranslate} from "@/shared/hooks";
import {CloseIcon, ListenIcon, MoveLeftIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {apiService} from "@/shared/api";
import {decodeBase64Audio, handlePlaySound} from "@/shared/utils/sound";

interface IScreenProps {
    props: IStudyScreenAddWord;
    onClose: ()=> void;
}

export const AddWordStudy: FC<IScreenProps> = ({props}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {newScreen} = useStudy();
    const [addWord, setAddWord] = useState<IStudyWord[]>([]);
    const [totalWords, setTotalWords] = useState([...props.words]);
    const [currentIndex, setCurrentIndex] = useState(0);
    const currentWord = totalWords[currentIndex];
    const {requiredWordsCount} = props;

    useEffect(() => {
        if (currentIndex + 4 >= totalWords.length) {
            apiService.study.getNextAddWordList().then((response) => {
                setTotalWords((prevState) => [...prevState, ...response])
            });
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
    const sendAddWord = useCallback(() => {
        apiService.study.addSelectedWords(addWord.map(item => ({
            word: item.word,
            translation: item.translation
        }))).then().finally(()=> {
            newScreen().then()
        });
    }, [addWord]);

    const handleBack = useCallback(() => {
        setCurrentIndex(prevState => prevState - 1)
        const wordWasAdded = addWord.some(word => 
            word.word === totalWords[currentIndex - 1].word);
        if (wordWasAdded) {
            setAddWord(prevWords => prevWords.slice(0, -1));
        }
    }, [currentIndex, addWord])
    const handleClose = useCallback(() => {
        navigate(NAVIGATION.LK);
    }, [navigate]);

    const handlePlayAudioSound = async (word: string) => {
        try {
            const response = await apiService.dictionary.getWordAudio(word);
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
            handlePlaySound(word, "en");
        }
    }

    return (
        <div className="pt-[20px] pb-[70px]">
            <button
                className="absolute right-[25px] top-[25px] cursor-pointer"
                onClick={handleClose}
                aria-label="Close"
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>
            {currentIndex > 0 && (
                <button
                    className={"absolute left-[25px] top-[23px] cursor-pointer hover:scale-105"}
                    onClick={handleBack}
                    aria-label={"Back"}
                >
                    <MoveLeftIcon className={"text-[#D1D1D1]"}/>
                </button>
            )}


            <div className={"mt-[20px] w-[70%] mx-auto"}>
                <ProgressBar
                    current={addWord.length}
                    total={requiredWordsCount}
                />
            </div>

            <div className="mt-[20px] flex flex-col items-center gap-4">
                <span className="text-[#d1d1d1] text-[16px] leading-[1.2]">
                    {replacePlaceholders(translation['widget.AddWordStudy.title'], {count: requiredWordsCount})}
                </span>
                <div className="w-[70%] h-[376px] bg-[#3f3f3f] rounded-[20px] flex items-center justify-center">
                    <div className="flex flex-col items-center gap-2.5">
                        <button 
                            onClick={()=>handlePlayAudioSound(currentWord.word)}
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

                <div className="flex justify-between w-[70%] mt-4 text-[16px] leading-[1] text-white">
                    <button onClick={handleSkip}
                            className={"w-[306px] h-[40px] flex justify-center items-center border border-[#D1D1D1] rounded-[10px] cursor-pointer"}>
                        {translation['widget.AddWordStudy.button.pass']}
                    </button>
                    {(addWord.length === requiredWordsCount - 1)
                        ? (
                            <button
                                onClick={sendAddWord}
                                className={"w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047]"}
                            >
                                {translation['widget.AddWordStudy.button.study']}
                            </button>
                        )
                        : (
                            <button
                                onClick={handleNext}
                                className={"w-[306px] h-[40px] flex justify-center items-center bg-[#43A047] rounded-[10px] cursor-pointer hover:bg-[#5CC85D] active:bg-[#43A047]"}
                            >
                                {translation['widget.AddWordStudy.button.addStudy']}
                            </button>
                        )}
                </div>
            </div>
        </div>
    );
};