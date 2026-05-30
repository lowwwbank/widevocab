import {type ChangeEvent, type FC, type ClipboardEvent, useCallback, useEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {IStudyScreenListenWord, IStudyScreenListenWordExercise} from "@/entities/stores";
import {BackspaceIcon, CloseIcon, HelpIcon, ListenIcon, SlowlyIcon} from "@/shared/icons";
import {DiacriticChipBar, ProgressBar} from "@/shared/ui";
import {useAllStore, useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {cn} from "@heroui/react";
import {getInputMode} from "./getInputMode";
import {handlePlaySound} from "@/shared/utils/sound";

type PlayingMode = "normal" | "slow" | null;

const NORMAL_RATE = 1;
const SLOW_RATE = 0.6;
const MAX_HELP_LEVELS = 3;

const renderHintMask = (word: string, level: number) => {
    const len = word.length;
    let shown = 0;
    if (level === 1) shown = 1;
    else if (level === 2) shown = Math.ceil(len / 2);
    else if (level >= 3) shown = len;

    return Array.from({length: len}).map((_, idx) => {
        const isShown = idx < shown;
        return (
            <span
                key={idx}
                className={isShown ? "text-[#F96443]" : "text-[#606060]"}
            >
                {isShown ? word[idx] : "_"}
            </span>
        );
    });
};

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
    const [audio, setAudio] = useState<HTMLAudioElement | null>(null);
    const [inputValue, setInputValue] = useState("");
    const [accumulatedInput, setAccumulatedInput] = useState("");
    const [remainingLetters, setRemainingLetters] = useState<Record<string, number>>({});
    const [checkStatus, setCheckStatus] = useState<boolean | null>(null);
    const [exercises, setExercises] = useState<IStudyScreenListenWordExercise[]>([]);
    const [playingMode, setPlayingMode] = useState<PlayingMode>(null);
    const [helpLevel, setHelpLevel] = useState(0);
    const wordAudio = exercises[currentIndex]?.audio;
    const base64Audio = wordAudio?.audioData ?? null;
    const audioFormat = wordAudio?.format ?? "mp3";
    const inputMode = getInputMode(profile?.studyLanguage ?? "en");
    const titleKey = inputMode === "LETTER_BANK"
        ? "widget.ListenWord.bankInstruction"
        : "widget.ListenWord.title";
    const hintRemaining = MAX_HELP_LEVELS - helpLevel;

    useEffect(() => {
        setExercises(props.exercises);
    }, [props.exercises]);

    useEffect(() => {
        const letters = exercises[currentIndex]?.letters;
        if (letters) {
            setRemainingLetters({...letters});
            setAccumulatedInput("");
        }
        setHelpLevel(0);
    }, [currentIndex, exercises]);

    const handleClose = useCallback(() => {
        onClose();
    }, [onClose]);

    useEffect(() => {
        if (!audio) return;
        const stopPulse = () => setPlayingMode(null);
        audio.addEventListener("ended", stopPulse);
        return () => {
            audio.removeEventListener("ended", stopPulse);
        };
    }, [audio]);

    const playWordAudio = useCallback(async (rate: number) => {
        if (audio) {
            audio.pause();
        }
        setPlayingMode(rate === SLOW_RATE ? "slow" : "normal");
        if (base64Audio) {
            const newAudio = new Audio();
            newAudio.src = `data:audio/${audioFormat};base64,${base64Audio}`;
            newAudio.playbackRate = rate;
            newAudio.addEventListener("canplaythrough", async () => {
                await newAudio.play();
            }, {once: true});
            newAudio.addEventListener("error", (e) => {
                console.error("Ошибка загрузки аудио", e);
                setPlayingMode(null);
            });
            setAudio(newAudio);
        } else if (exercises[currentIndex]?.word) {
            const utterance = handlePlaySound(exercises[currentIndex].word, profile?.studyLanguage ?? "en", rate);
            utterance.addEventListener("end", () => setPlayingMode(null), {once: true});
            utterance.addEventListener("error", () => setPlayingMode(null), {once: true});
        }
    }, [audio, base64Audio, audioFormat, currentIndex, exercises, profile?.studyLanguage]);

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

    const handleHintClick = useCallback(() => {
        setHelpLevel(prev => Math.min(prev + 1, MAX_HELP_LEVELS));
    }, []);

    const handleBlockCopyPaste = (e: ClipboardEvent<HTMLInputElement>) => {
        e.preventDefault();
    };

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
                    current={currentIndex}
                    total={exercises.length}
                    isError={checkStatus === false}
                />
            </div>

            <div className="mt-[20px] flex-1 flex flex-col items-center justify-center gap-[20px] sm:gap-[30px]">
                <span className="text-[#d1d1d1] text-[18px] leading-[1.2]">
                    {checkStatus === null
                        ? translation[titleKey]
                        : checkStatus
                            ? (<span className={"text-[#43A047]"}>{translation["common.correct"]}</span>)
                            : (<span className={"text-[#FF6F61]"}>{translation["common.error"]}</span>)
                    }
                </span>
                <div
                    className={cn(
                        "relative w-[90%] sm:w-[80%] md:w-[70%] h-[200px] sm:h-[240px] md:h-[280px] lg:h-[376px] bg-[#3f3f3f] rounded-[12px] sm:rounded-[20px] flex items-center justify-center border",
                        (checkStatus === null)
                            ? "border-[#3f3f3f]"
                            : checkStatus
                                ? "border-[#43A047]"
                                : "border-[#FF6F61]"
                    )}
                >
                    <button
                        onClick={handleHintClick}
                        disabled={hintRemaining === 0}
                        aria-label={translation["widget.ListenWord.button.hint"]}
                        className="absolute top-[15px] right-[15px] w-[40px] h-[40px] sm:w-[44px] sm:h-[44px] rounded-full bg-[#515151] flex items-center justify-center cursor-pointer hover:bg-[#7C7C7C] transition-colors disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:bg-[#515151]"
                    >
                        <HelpIcon size={22} className="text-white sm:w-[24px] sm:h-[24px]"/>
                        {hintRemaining > 0 && (
                            <span className="absolute -top-1 -right-1 min-w-[18px] h-[18px] px-1 rounded-full bg-[#F96443] text-white text-[10px] font-bold flex items-center justify-center leading-none">
                                {hintRemaining}
                            </span>
                        )}
                    </button>

                    <div className="flex flex-col items-center gap-5 sm:gap-6">
                        <div className="flex flex-row items-center justify-center gap-[24px] sm:gap-[32px]">
                            <div className="flex flex-col items-center gap-[8px] sm:gap-[10px]">
                                <button
                                    onClick={() => playWordAudio(NORMAL_RATE)}
                                    aria-label={translation["widget.ListenWord.button.play"]}
                                    className={cn(
                                        "w-[60px] h-[60px] sm:w-[72px] sm:h-[72px] pl-[3px] sm:pl-[4px] rounded-full bg-[#515151] flex items-center justify-center cursor-pointer hover:bg-[#7C7C7C] transition-colors active:scale-95",
                                        playingMode === "normal" && "animate-pulse-ring",
                                    )}
                                >
                                    <ListenIcon className="text-white sm:w-[32px] sm:h-[26px]" width={28} height={22}/>
                                </button>
                                <span className={cn(
                                    "text-[11px] sm:text-[12px] tracking-[0.3px] leading-none",
                                    playingMode === "normal" ? "text-[#43A047]" : "text-[#A5A5A5]",
                                )}>1×</span>
                            </div>
                            <div className="flex flex-col items-center gap-[8px] sm:gap-[10px]">
                                <button
                                    onClick={() => playWordAudio(SLOW_RATE)}
                                    aria-label={translation["widget.ListenWord.button.playSlow"]}
                                    className={cn(
                                        "w-[60px] h-[60px] sm:w-[72px] sm:h-[72px] rounded-full bg-[#515151] flex items-center justify-center cursor-pointer hover:bg-[#7C7C7C] transition-colors active:scale-95",
                                        playingMode === "slow" && "animate-pulse-ring",
                                    )}
                                >
                                    <SlowlyIcon className="text-white sm:w-[32px] sm:h-[27px]" width={28} height={24}/>
                                </button>
                                <span className={cn(
                                    "text-[11px] sm:text-[12px] tracking-[0.3px] leading-none",
                                    playingMode === "slow" ? "text-[#43A047]" : "text-[#A5A5A5]",
                                )}>0.6×</span>
                            </div>
                        </div>
                        {exercises[currentIndex]?.word && (
                            <div
                                aria-hidden={helpLevel === 0}
                                className={cn(
                                    "text-[18px] sm:text-[20px] tracking-[4px] leading-none",
                                    helpLevel === 0 && "invisible",
                                )}
                            >
                                {renderHintMask(exercises[currentIndex].word, helpLevel)}
                            </div>
                        )}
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
                            disabled={accumulatedInput.length === 0}
                            className="w-full h-[48px] bg-[#43A047] disabled:bg-[#3f3f3f] active:bg-[#5CC85D] rounded-[10px] text-[#FFFFFF] disabled:text-[#a5a5a5] disabled:opacity-70 text-[16px] leading-[19px] cursor-pointer disabled:cursor-auto hover:bg-[#43A047] transition-colors"
                        >
                            {translation["common.check"]}
                        </button>
                    </div>
                ) : (
                    <div className="flex flex-col w-[90%] sm:w-[80%] md:w-[70%] mt-4 gap-[15px] max-w-[468px] lg:max-w-[520px]">
                        {inputMode === "TYPING_DIACRITICS" && profile && (
                            <DiacriticChipBar
                                studyLanguage={profile.studyLanguage}
                                onPick={handleDiacriticPick}
                            />
                        )}
                        <div className="relative w-full">
                            <input
                                type="text"
                                value={inputValue}
                                onChange={handleInputChange}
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
                                    "w-full h-[67px] px-[18px] rounded-[10px] border bg-transparent text-white text-[18px] leading-[1.2] outline-none",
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
                            className="w-full h-[48px] bg-[#43A047] disabled:bg-[#3f3f3f] active:bg-[#5CC85D] rounded-[10px] text-[#FFFFFF] disabled:text-[#a5a5a5] text-[16px] leading-[19px] cursor-pointer disabled:cursor-auto hover:bg-[#43A047] transition-colors"
                            disabled={inputValue.length === 0}
                        >
                            {translation["common.check"]}
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
}
