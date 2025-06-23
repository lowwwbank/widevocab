import {cn} from "@heroui/react";
import {useNavigate} from "react-router-dom";
import {type FC, useCallback, useState, useMemo, useEffect} from "react";
import {NAVIGATION} from "@/const";
import type {IStudyScreenMakePairs} from "@/entities/stores";
import {useAllStore, useErrors, useTranslate} from "@/shared/hooks";
import {CloseIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {WordsColumn} from "./WordsColumn";

interface IScreenProps {
    props: IStudyScreenMakePairs;
    checkAnswer: (word: string, translation: string) => Promise<{ status: boolean; }>;
    onClose: () => void;
    mainStore: "studyStore" | "studyRepeatStore";
}

export const MakingPairs: FC<IScreenProps> = ({props, checkAnswer, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {newScreen} = useAllStore(mainStore);
    const {errorWrapper} = useErrors();
    const {pairs} = props;

    const [selectedLeftWord, setSelectedLeftWord] = useState<string | null>(null);
    const [selectedRightWord, setSelectedRightWord] = useState<string | null>(null);
    const [checkStatusPair, setCheckStatusPair] = useState<boolean | null>(null);
    const [matchedPairs, setMatchedPairs] = useState<Array<{ word: string, translation: string }>>([]);
    const [isChecking, setIsChecking] = useState(false);

    const leftWords = useMemo(() => pairs.text, [pairs.text]);
    const rightWords = useMemo(() => pairs.translation, [pairs.translation]);

    const checkPair = useCallback(async (word: string, translationWord: string) => {
        if (isChecking) return;
        setIsChecking(true);
        try {
            const {status} = await checkAnswer(word, translationWord);
            setCheckStatusPair(status);
            if (status) {
                setMatchedPairs(
                    prev => (
                        prev.some(pair => pair.word === word)
                            ? prev
                            : [...prev, {word, translation: translationWord}]
                    )
                );
            }
            setTimeout(() => {
                setSelectedLeftWord(null);
                setSelectedRightWord(null);
                setCheckStatusPair(null);
            }, 1000);
        } catch (error) {
            setCheckStatusPair(false);
            setTimeout(() => {
                setSelectedLeftWord(null);
                setSelectedRightWord(null);
                setCheckStatusPair(null);
            }, 1000);
        } finally {
            setIsChecking(false);
        }
    }, [isChecking]);
    useEffect(() => {
        if (matchedPairs.length === leftWords.length) {
            errorWrapper(() => (
                newScreen()
            ), "makingPairs_newScreen").then();
        }
    }, [matchedPairs]);

    const handleLeftWordSelect = useCallback((word: string) => {
        if (isChecking) return;
        if (matchedPairs.some(pair => pair.word === word)) return;
        const newLeft = word;
        setSelectedLeftWord(newLeft);
        setCheckStatusPair(null);
        if (selectedRightWord && newLeft) {
            checkPair(newLeft, selectedRightWord).then();
        }
    }, [isChecking, matchedPairs, selectedRightWord, checkPair]);

    const handleRightWordSelect = useCallback((word: string) => {
        if (isChecking) return;
        if (matchedPairs.some(pair => pair.translation === word)) return;
        const newRight = word;
        setSelectedRightWord(newRight);
        setCheckStatusPair(null);
        if (selectedLeftWord && newRight) {
            checkPair(selectedLeftWord, newRight).then();
        }
    }, [isChecking, matchedPairs, selectedLeftWord, checkPair]);

    const isWordMatchedLeft = useCallback((word: string) => matchedPairs.some(pair => pair.word === word), [matchedPairs]);
    const isWordMatchedRight = useCallback((word: string) => matchedPairs.some(pair => pair.translation === word), [matchedPairs]);

    const handleClose = useCallback(() => {
        onClose();
        navigate(NAVIGATION.LK);
    }, [navigate]);

    return (
<div className="pt-[20px] pb-[70px]">
            <button
                className="absolute right-[25px] top-[25px] cursor-pointer"
                onClick={handleClose}
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>

            <div className={"mt-[20px] w-[70%] mx-auto"}>
                <ProgressBar
                    current={matchedPairs.length}
                    total={pairs.text.length}
                    isError={checkStatusPair === false}
                />
            </div>

            <div className="mt-[20px] flex flex-col items-center gap-[30px]">
                <span className="text-[#d1d1d1] text-[16px] leading-[1.2]">
                    {checkStatusPair === null
                        ? translation["widget.MakingPairs.title"]
                        : checkStatusPair
                            ? (<span className={"text-[#43A047] text-[24px]"}>{translation["common.correct"]}</span>)
                            : (<span className={"text-[#FF6F61] text-[24px]"}>{translation["common.error"]}</span>)
                    }
                </span>
                <div
                    className={cn(
                        "flex items-center justify-center",
                        (checkStatusPair === null)
                            ? "border-[#3f3f3f]"
                            : checkStatusPair
                                ? "border-[#43A047]"
                                : "border-[#FF6F61]"
                    )}
                >
                    <div className="flex w-full h-full justify-center items-center">
                        <div className="flex gap-[30px]">
                            <WordsColumn
                                words={leftWords}
                                isWordMatched={isWordMatchedLeft}
                                selectedWord={selectedLeftWord}
                                checkStatusPair={checkStatusPair}
                                handleWordSelect={handleLeftWordSelect}
                                isChecking={isChecking}
                            />

                            <WordsColumn
                                words={rightWords}
                                isWordMatched={isWordMatchedRight}
                                selectedWord={selectedRightWord}
                                checkStatusPair={checkStatusPair}
                                handleWordSelect={handleRightWordSelect}
                                isChecking={isChecking}
                            />
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}