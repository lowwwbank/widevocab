import {cn} from "@heroui/react";
import {type FC, useCallback, useEffect, useMemo, useRef, useState} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {CloseIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {useAllStore, useErrors, useTranslate} from "@/shared/hooks";
import type {IStudyScreenSpellingInput} from "@/entities/stores";
import {LetterBox} from "@/widgets/SpellingInput/ui/LettersBox.tsx";

interface IScreenProps {
    props: IStudyScreenSpellingInput;
    checkAnswer: (wordId: number, text: string, mistakeCount: number) => Promise<{ status: boolean }>;
    onClose: ()=> void;
    mainStore: "studyStore" | "studyRepeatStore";
}

export const SpellingInput: FC<IScreenProps> = ({props, checkAnswer, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {newScreen} = useAllStore(mainStore);
    const {errorWrapper, handlerError} = useErrors();

    const [currentIndex, setCurrentIndex] = useState(0);
    const [userInput, setUserInput] = useState("");
    const [remainingLetters, setRemainingLetters] = useState<
        Record<string, number>
    >(props.words?.[0]?.letters ? {...props.words[0].letters} : {});
    const [errorPosition, setErrorPosition] = useState<number | null>(null);
    const [lastErrorChar, setLastErrorChar] = useState<string | null>(null);

    const inputRef = useRef<HTMLInputElement>(null);
    const mistakeCountRef = useRef(0);
    const currentWord = props.words?.[currentIndex];

    const triggerError = (char: string) => {
        mistakeCountRef.current += 1;
        setErrorPosition(userInput.length);
        setLastErrorChar(char);
        setTimeout(() => setErrorPosition(null), 1000);
    }

    const submitWord = useCallback(
        async (text: string) => {
            const response = await errorWrapper(
                () => checkAnswer(currentWord.wordId, text, mistakeCountRef.current),
                "SpellingInput_checkAnswer"
            );
            if (!response || !response.status) {
                const lastChar = text.slice(-1);
                setUserInput(prev => prev.slice(0, -1));
                setRemainingLetters(prev => ({...prev, [lastChar]: prev[lastChar] + 1}));
                setLastErrorChar(lastChar);
                return;
            }

            setTimeout(() => {
                if (currentIndex === props.words.length - 1) {
                    newScreen().then();
                } else {
                    setCurrentIndex(prev => prev + 1);
                }
            }, 500);
        },
        [currentWord, currentIndex, props.words.length]
    );

    const handleLetterInput = useCallback(
        (char: string) => {
            const lowerChar = char.toLowerCase();
            if (!remainingLetters[lowerChar]) {
                return triggerError(lowerChar);
            }

            const expectedChar = currentWord.studyLangWord[userInput.length]?.toLowerCase();
            if (expectedChar !== lowerChar) {
                return triggerError(lowerChar);
            }

            const newInput = userInput + lowerChar;
            setUserInput(newInput);
            setRemainingLetters(prev => ({
                ...prev,
                [lowerChar]: prev[lowerChar] - 1
            }));
            setErrorPosition(null);

            if (newInput.length === currentWord.studyLangWord.length) {
                void submitWord(newInput);
            }
        },
        [remainingLetters, userInput, currentWord, submitWord]
    );

    const handleBackspace = useCallback(() => {
        if (!userInput.length) {
            return;
        }
        const lastChar = userInput.slice(-1);
        setUserInput(prev => prev.slice(0, -1));
        setRemainingLetters(prev => ({...prev, [lastChar]: prev[lastChar] + 1}));
    }, [userInput]);

    useEffect(() => {
        const handleKeyDown = (e: KeyboardEvent) => {
            if (e.key === "Backspace") {
                handleBackspace();
            } else if (e.key === " ") {
                e.preventDefault();
                handleLetterInput(" ");
            } else if (/^\p{L}$/u.test(e.key)) {
                handleLetterInput(e.key);
            }
        }

        window.addEventListener("keydown", handleKeyDown);
        return () => window.removeEventListener("keydown", handleKeyDown);
    }, [handleLetterInput, handleBackspace]);

    useEffect(() => {
        setUserInput("");
        setErrorPosition(null);
        mistakeCountRef.current = 0;
        if (currentWord?.letters) {
            setRemainingLetters(
                Object.fromEntries(
                    Object.entries(currentWord.letters).map(
                        ([letter, count])=> [letter.toLowerCase(), count]
                    )
                )
            );
        }
    }, [currentWord]);

    useEffect(() => {
        if (lastErrorChar) {
            const timer = setTimeout(() => setLastErrorChar(null), 1000);
            return () => clearTimeout(timer);
        }
    }, [lastErrorChar]);
    useEffect(()=> {
        return handlerError((error)=> {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                console.error(error.message)
            }
        }, ["SpellingInput_checkAnswer"]);
    }, []);
    const handleClose = () => {
        onClose();
    }
    const lettersCountBox = useMemo(()=>(
        Object.values(currentWord.letters).reduce((a, b) => a + b)
    ), [currentWord.letters]);

    return (
        <div className="pt-[45px] sm:pt-[20px] pb-[30px] flex-1 flex flex-col">
            <button
                className="absolute right-[15px] sm:right-[25px] top-[15px] sm:top-[25px] p-2 cursor-pointer"
                onClick={handleClose}
                aria-label="Close"
            >
                <CloseIcon size={12} className="text-[#D1D1D1]"/>
            </button>

            <div className="mt-[20px] w-[90%] sm:w-[80%] md:w-[70%] mx-auto">
                <ProgressBar current={currentIndex} total={props.words.length}/>
            </div>

            <div className="mt-[20px] flex-1 flex flex-col items-center justify-center gap-[20px] sm:gap-[30px]">
                <span className="text-[#d1d1d1] text-[18px] leading-[1.2]">
                    {translation["widget.SpellingInput.instruction"]}
                </span>

                <div
                    className="w-[90%] sm:w-[80%] md:w-[70%] h-[200px] sm:h-[240px] md:h-[280px] lg:h-[376px] bg-[#3f3f3f] rounded-[12px] sm:rounded-[20px] flex items-center justify-center"
                    style={{
                        animation: "fadeIn 0.5s ease",
                        opacity: (userInput.length === 0 ? 1 : 0.95),
                        transition: "opacity 0.3s ease"
                    }}
                >
                    <h3 className="text-white text-[22px] sm:text-[26px] md:text-[30px] lg:text-[36px] lg:font-medium text-center">
                        {currentWord.userLangWord}
                    </h3>
                </div>

                <div className="w-[90%] sm:w-[80%] md:w-[70%] flex flex-col items-center space-y-6">
                    <div className="flex flex-wrap justify-center mb-4 gap-1 sm:gap-2">
                        {Array.from({ length: lettersCountBox }, (_, idx) => (
                            <LetterBox
                                key={idx}
                                char={userInput[idx] || ""}
                                isError={errorPosition === idx}
                                isFilled={idx < userInput.length}
                            />
                        ))}
                    </div>

                    <input
                        ref={inputRef}
                        type="text"
                        value={userInput}
                        onChange={() => {}}
                        className="absolute opacity-0 pointer-events-none"
                        autoFocus={true}
                    />

                    <div className="mt-4 flex flex-wrap justify-center gap-3 sm:gap-4">
                        {Object.entries(remainingLetters).map(([char, count]) => {
                            const used = count === 0;
                            return (
                                <button
                                    key={char}
                                    onClick={() => handleLetterInput(char)}
                                    disabled={used}
                                    className={cn(
                                        "relative w-[44px] h-[44px] sm:w-[48px] sm:h-[48px] rounded-[10px] flex items-center justify-center",
                                        "transition-all duration-200",
                                        used
                                            ? "opacity-[0.35] pointer-events-none"
                                            : "hover:scale-[1.08]",
                                        "border-2 border-transparent hover:border-white/30",
                                        lastErrorChar === char
                                            ? "animate-pulseError bg-[#FF6F61]"
                                            : "bg-[#515151]"
                                    )}
                                >
                                    <span className="text-white font-medium animate-popIn">
                                        {char}
                                    </span>
                                    <div
                                        className="absolute -top-[4px] -right-[4px] sm:-top-[5px] sm:-right-[5px] bg-white text-[#1D1A1A] rounded-full text-[10px] sm:text-[11px] font-bold px-1 scale-90 hover:scale-100 transition-transform"
                                    >
                                        {count}
                                    </div>
                                </button>
                            );
                        })}
                    </div>
                </div>
            </div>
        </div>
    );
}
