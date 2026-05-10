import {type ChangeEvent, type FC, type MouseEvent, type ClipboardEvent, useCallback, useEffect, useRef, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {IStudyScreenListenWord, IStudyScreenListenWordExercise} from "@/entities/stores";
import {BackspaceIcon, CloseIcon, HelpIcon, ListenIcon} from "@/shared/icons";
import {DiacriticChipBar, ProgressBar} from "@/shared/ui";
import {useAllStore, useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {cn} from "@heroui/react";
import {AudioBar} from "./AudioBar";
import {getInputMode} from "./getInputMode";
import {handlePlaySound} from "@/shared/utils/sound";
 
const NUM_BARS = 20;
 
interface IScreenProps {
    props: IStudyScreenListenWord;
    checkAnswer: (wordId: number, text: string) => Promise<{ status: boolean }>;
    onClose: ()=> void;
    mainStore: "studyStore" | "studyRepeatStore";
}
 
export const ListenWord: FC<IScreenProps> = ({props, checkAnswer, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const {newScreen} = useAllStore(mainStore);
    const {errorWrapper, handlerError} = useErrors();
    const [currentIndex, setCurrentIndex] = useState(0);
    const [audioBars, setAudioBars] = useState<number[]>([]);
    const [progress, setProgress] = useState(0);
    const [audio, setAudio] = useState<HTMLAudioElement | null>(null);
    const [inputValue, setInputValue] = useState("");
    const [accumulatedInput, setAccumulatedInput] = useState("");
    const [remainingLetters, setRemainingLetters] = useState<Record<string, number>>({});
    const animationRef = useRef<number>();
    const progressResetRef = useRef<number>();
    const [checkStatus, setCheckStatus] = useState<boolean | null>(null);
    const [exercises, setExercises] = useState<IStudyScreenListenWordExercise[]>([]);
    const [isButtonDisable, setIsButtonDisable] = useState(false);
    const wordAudio = exercises[currentIndex]?.audio;
    const base64Audio = wordAudio?.audioData ?? null;
    const audioFormat = wordAudio?.format ?? "mp3";
    const maxLength = exercises[currentIndex]?.maxLength;
    const inputMode = getInputMode(profile?.studyLanguage ?? "en");
    const titleKey = inputMode === "LETTER_BANK"
        ? "widget.ListenWord.bankInstruction"
        : "widget.ListenWord.title";
 
    const updateProgress = () => {
        if (!audio) return;
        const current = audio.currentTime;
        const duration = audio.duration || 1;
        const progress = Math.ceil((current / duration)*NUM_BARS);
        setProgress(progress/NUM_BARS);
        animationRef.current = requestAnimationFrame(updateProgress);
    };
 
    useEffect(() => {
        const randomHeights = Array.from({length: NUM_BARS}, () => Math.random() * 1.5 + 0.5);
        setAudioBars(randomHeights);
        return () => {
            if (progressResetRef.current) {
                clearTimeout(progressResetRef.current);
            }
        };
    }, []);
 
    useEffect(() => {
        setExercises(props.exercises);
    }, [props.exercises]);

    useEffect(() => {
        const letters = exercises[currentIndex]?.letters;
        if (letters) {
            setRemainingLetters({...letters});
            setAccumulatedInput("");
        }
    }, [currentIndex, exercises]);

    const handleClose = useCallback(() => {
        onClose();
    }, [onClose]);
 
    useEffect(() => {
        if (!audio) return;
 
        const handlePlay = () => {
            if (animationRef.current){
                cancelAnimationFrame(animationRef.current);
            }
            animationRef.current = requestAnimationFrame(updateProgress);
        };
 
        const handlePauseEnd = () => {
            if (animationRef.current){
                cancelAnimationFrame(animationRef.current);
            }
        };
 
        audio.addEventListener("play", handlePlay);
        audio.addEventListener("pause", handlePauseEnd);
        audio.addEventListener("ended", handlePauseEnd);
 
        return () => {
            audio.removeEventListener("play", handlePlay);
            audio.removeEventListener("pause", handlePauseEnd);
            audio.removeEventListener("ended", handlePauseEnd);
            if (animationRef.current){
                cancelAnimationFrame(animationRef.current);
            }
        };
    }, [audio]);
 
    const playWordAudio = useCallback(async () => {
        if (base64Audio) {
            const audio = new Audio();
            audio.src = `data:audio/${audioFormat};base64,${base64Audio}`;
            audio.addEventListener("canplaythrough", async () => {
                await audio.play();
            }, {once: true});
            setAudio(audio)
            audio.addEventListener("error", (e) => {
                console.error("Ошибка загрузки аудио", e);
            });
        } else if (exercises[currentIndex]?.word) {
            const utterance = handlePlaySound(exercises[currentIndex].word, profile?.studyLanguage ?? "en");

            // ~80мс на символ + 400мс базовых — оценка длительности SpeechSynthesis
            const estimatedDuration = exercises[currentIndex].word.length * 80 + 400;

            if (progressResetRef.current) {
                clearTimeout(progressResetRef.current);
            }

            utterance.addEventListener("start", () => {
                setProgress(0);
                const startTime = performance.now();

                const animate = () => {
                    const elapsed = performance.now() - startTime;
                    const p = Math.min(elapsed / estimatedDuration, 1);
                    setProgress(p);
                    if (p < 1) {
                        animationRef.current = requestAnimationFrame(animate);
                    }
                };
                animationRef.current = requestAnimationFrame(animate);
            });

            utterance.addEventListener("end", () => {
                if (animationRef.current) {
                    cancelAnimationFrame(animationRef.current);
                }
                setProgress(1);
                progressResetRef.current = window.setTimeout(() => setProgress(0), 300);
            });
        }
    }, [base64Audio, audioFormat, currentIndex, exercises, profile?.studyLanguage]);
 
    const handleInputChange = (e: ChangeEvent<HTMLInputElement>) =>  (
        setInputValue(e.target.value)
    );

    const handleDiacriticPick = useCallback((char: string) => {
        setInputValue(prev => prev + char);
    }, []);

    const handleLetterPick = useCallback((char: string) => {
        setAccumulatedInput(prev => prev + char);
        setRemainingLetters(prev => ({...prev, [char]: (prev[char] ?? 0) - 1}));
    }, []);

    const handleBackspace = useCallback(() => {
        if (accumulatedInput.length === 0) return;
        const lastChar = accumulatedInput[accumulatedInput.length - 1];
        setAccumulatedInput(prev => prev.slice(0, -1));
        setRemainingLetters(prev => ({...prev, [lastChar]: (prev[lastChar] ?? 0) + 1}));
    }, [accumulatedInput]);

const handleCheck = useCallback(async ()=> {
    const text = inputMode === "LETTER_BANK" ? accumulatedInput : inputValue;
    const result = await errorWrapper(() => (
        checkAnswer(exercises[currentIndex].wordId, text)
    ), "listenWord_checkAnswer");
    if (!result) return;
    const {status} = result;
    setCheckStatus(status);
    const isLastExercise = currentIndex === exercises.length - 1;
    setTimeout(() => {
        setCheckStatus(null);
        if (inputMode === "LETTER_BANK") {
            setAccumulatedInput("");
        } else {
            setInputValue("");
        }
        if (status) {
            if (isLastExercise) {
                errorWrapper(() => newScreen(), "listenWord_newScreen").then();
            } else {
                setCurrentIndex((prevState) => prevState + 1);
            }
        } else {
            setExercises(prev => {
                const newArray = [...prev];
                newArray.push(newArray.splice(currentIndex, 1)[0]);
                return newArray;
            });
            if (isLastExercise && exercises.length === 1) {
                errorWrapper(() => newScreen(), "listenWord_newScreen").then();
            }
        }
    }, 1000);
}, [inputValue, accumulatedInput, inputMode, currentIndex, exercises.length, newScreen, errorWrapper]);

useEffect(() => {
    return handlerError((error) => {
        navigate(error.status === "403" ? NAVIGATION.AUTH : NAVIGATION.ERROR);
    }, ["listenWord_checkAnswer", "listenWord_newScreen"]);
}, []);
 
    const handlerClickBar = useCallback(async (e: MouseEvent<HTMLDivElement>) => {
        if (!base64Audio) return;
        const rect = (e.currentTarget as HTMLDivElement).getBoundingClientRect();
        const clickX = e.clientX - rect.left;
        const percent = Math.min(Math.max(clickX / rect.width, 0), 1);
 
        if (audio && audio.duration) {
            audio.currentTime = percent * audio.duration;
            if (audio.paused) {
                await audio.play();
            }
            return;
        }
 
        const newAudio = new Audio();
        newAudio.src = `data:audio/${audioFormat};base64,${base64Audio}`;
        newAudio.addEventListener("canplaythrough", async () => {
            newAudio.currentTime = percent * newAudio.duration;
            await newAudio.play();
        }, { once: true });
 
        newAudio.addEventListener("error", (e) => {
            console.error("Ошибка загрузки аудио", e);
        });
 
        setAudio(newAudio);
    }, [audio, base64Audio]);
 
    const handlerClickHelp = useCallback(() => {
        const saveInput = inputValue;
        setInputValue(exercises[currentIndex].word);
        setIsButtonDisable(true);
        setTimeout(() => {
            setInputValue(saveInput);
            setIsButtonDisable(false);
        }, 2000);
    }, [inputValue, exercises, currentIndex]);

    const handleBlockCopyPaste = (e: ClipboardEvent<HTMLInputElement>) => {
        e.preventDefault();
    };
 
    return (
        <div className="pt-[45px] sm:pt-[20px] pb-[30px]">
            <button
                className="absolute right-[15px] sm:right-[25px] top-[15px] sm:top-[25px] p-2 cursor-pointer"
                onClick={handleClose}
                aria-label="Close"
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>
 
            <div className={"mt-[20px] w-[90%] sm:w-[80%] md:w-[70%] mx-auto"}>
                <ProgressBar
                    current={currentIndex}
                    total={exercises.length}
                    isError={checkStatus === false}
                />
            </div>
 
            <div className="mt-[20px] flex flex-col items-center gap-4">
                <div className="text-[#d1d1d1] text-[18px] leading-[1.2]">
                    {checkStatus === null
                        ? translation[titleKey]
                        : checkStatus
                            ? (<div className={"text-[#43A047]"}>{translation["common.correct"]}</div>)
                            : (<div className={"text-[#FF6F61]"}>{translation["common.error"]}</div>)
                    }
                </div>
                <div
                    className={cn(
                        "relative w-[90%] sm:w-[80%] md:w-[70%] h-[280px] sm:h-[340px] md:h-[376px] bg-[#3f3f3f] rounded-[12px] sm:rounded-[20px] flex items-center justify-center border",
                        (checkStatus === null)
                            ? "border-[#3f3f3f]"
                            : checkStatus
                                ? "border-[#43A047]"
                                : "border-[#FF6F61]"
                    )}
                >
                    <button
                        onClick={handlerClickHelp}
                        className={"absolute top-[15px] right-[15px] cursor-pointer group hover:"}
                    >
                        <HelpIcon
                            size={25}
                            className={"text-white transition-colors duration-200 group-hover:text-[#FF7F50]"}
                        />
                    </button>
                    <div className="flex flex-col items-center gap-[10px]">
                        <button
                            onClick={playWordAudio}
                            className="pl-[3px] w-[41px] h-[41px] flex items-center justify-center bg-[#515151] rounded-full cursor-pointer hover:bg-[#7C7C7C] transition-colors"
                            aria-label="Play pronunciation"
                        >
                            <ListenIcon
                                className={"text-white"}
                                width={21}
                                height={17}
                            />
                        </button>
 
                        <div
                            className="flex items-center justify-center gap-[3px] h-[50px] cursor-pointer"
                            onClick={handlerClickBar}
                        >
                            <AudioBar bars={audioBars} activeIndex={Math.floor(progress * NUM_BARS)}/>
                        </div>
                    </div>
                </div>
                {inputMode === "LETTER_BANK" ? (
                    <div className="mx-auto w-[90%] sm:w-[80%] md:w-[70%] mt-[22px] sm:mt-[30px] flex flex-col gap-[22px] sm:gap-[26px] max-w-[528px]">
                        <div className="flex flex-wrap justify-center gap-[6px] sm:gap-[8px]">
                            {Array.from({length: exercises[currentIndex]?.word.length ?? 0}).map((_, idx) => (
                                <span
                                    key={idx}
                                    className={cn(
                                        "w-[38px] h-[44px] sm:w-[40px] sm:h-[48px] flex items-center justify-center border-b-2 text-[22px] sm:text-[24px] text-white",
                                        idx < accumulatedInput.length ? "border-[#43A047]" : "border-[#656565]",
                                    )}
                                >
                                    {accumulatedInput[idx] ?? ""}
                                </span>
                            ))}
                        </div>
                        <div className="flex flex-wrap items-center justify-center gap-[14px] sm:gap-[16px]">
                            <div className="flex flex-wrap justify-center gap-[10px] sm:gap-[12px]">
                                {Object.keys(exercises[currentIndex]?.letters ?? {}).map((char) => {
                                    const remaining = remainingLetters[char] ?? 0;
                                    const used = remaining === 0;
                                    return (
                                        <button
                                            key={char}
                                            type="button"
                                            onClick={() => handleLetterPick(char)}
                                            disabled={used}
                                            className={cn(
                                                "relative w-[44px] h-[44px] sm:w-[48px] sm:h-[48px] bg-[#515151] border-2 border-transparent rounded-[10px] text-white text-[18px] sm:text-[20px] inline-flex items-center justify-center transition-[transform,border-color,opacity] duration-150",
                                                used
                                                    ? "opacity-[0.35] pointer-events-none"
                                                    : "hover:scale-[1.08] hover:border-white/30",
                                            )}
                                        >
                                            {char}
                                            <span className="absolute -top-[4px] -right-[4px] sm:-top-[5px] sm:-right-[5px] min-w-[16px] h-[16px] sm:min-w-[18px] sm:h-[18px] px-[4px] sm:px-[5px] rounded-full bg-white text-[#1D1A1A] text-[10px] sm:text-[11px] font-bold inline-flex items-center justify-center">
                                                {remaining}
                                            </span>
                                        </button>
                                    );
                                })}
                            </div>
                            <button
                                type="button"
                                onClick={handleBackspace}
                                aria-label="Backspace"
                                className="w-[52px] h-[44px] sm:w-[56px] sm:h-[48px] border border-[#656565] rounded-[10px] text-[#D1D1D1] inline-flex items-center justify-center transition-all duration-150 hover:border-white hover:text-white"
                            >
                                <BackspaceIcon size={20} className="sm:w-[22px] sm:h-[22px]"/>
                            </button>
                        </div>
                        <button
                            onClick={handleCheck}
                            disabled={isButtonDisable || accumulatedInput.length === 0}
                            className="w-full h-[40px] bg-[#43A047] disabled:bg-[#3f3f3f] active:bg-[#5CC85D] rounded-[10px] text-[#FFFFFF] disabled:text-[#a5a5a5] disabled:opacity-70 text-[16px] leading-[19px] cursor-pointer disabled:cursor-auto hover:bg-[#43A047] transition-colors"
                        >
                            {translation["common.check"]}
                        </button>
                    </div>
                ) : (
                    <div className="flex flex-col w-[90%] sm:w-[80%] md:w-[70%] mt-4 gap-[15px] max-w-[468px]">
                        {inputMode === "TYPING_DIACRITICS" && profile && (
                            <DiacriticChipBar
                                studyLanguage={profile.studyLanguage}
                                onPick={handleDiacriticPick}
                            />
                        )}
                        <div className={cn("relative w-full", isButtonDisable && "select-none")}>
                            <input
                                type="text"
                                value={inputValue}
                                onChange={handleInputChange}
                                maxLength={maxLength}
                                onKeyDown={async (e) => {
                                    if (e.key === "Enter" && inputValue.length > 0) {
                                        await handleCheck();
                                    }
                                }}
                                onCopy={handleBlockCopyPaste}
                                onCut={handleBlockCopyPaste}
                                onPaste={handleBlockCopyPaste}
                                placeholder={translation["widget.ListenWord.placeholder"]}
                                className={cn(
                                    "w-full h-[67px] px-[15px] pt-[15px] pb-[39px] rounded-[10px] border bg-transparent text-white  text-[14px] leading-[13px] outline-none",
                                    (checkStatus === null)
                                        ? "border-[#d1d1d1] placeholder-[#606060]"
                                        : checkStatus
                                            ? "border-[#43A047] placeholder-[#43A047]"
                                            : "border-[#FF6F61] placeholder-[#FF6F61]",
                                )}
                            />
                        </div>
                        <button
                            onClick={handleCheck}
                            className="w-full h-[40px] bg-[#43A047] disabled:bg-[#3f3f3f] active:bg-[#5CC85D] rounded-[10px] text-[#FFFFFF] disabled:text-[#a5a5a5] text-[16px] leading-[19px] cursor-pointer disabled:cursor-auto hover:bg-[#43A047] transition-colors"
                            disabled={isButtonDisable || inputValue.length === 0}
                        >
                            {translation["common.check"]}
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
}