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

    const [selectedLeftIndex, setSelectedLeftIndex] = useState<number | null>(null);
    const [selectedRightIndex, setSelectedRightIndex] = useState<number | null>(null);
    const [checkStatusPair, setCheckStatusPair] = useState<boolean | null>(null);
    const [matchedPairs, setMatchedPairs] = useState<Array<{ leftIndex: number, rightIndex: number }>>([]);
    const [isChecking, setIsChecking] = useState(false);

    const leftWords = useMemo(() => pairs.text, [pairs.text]);
    const rightWords = useMemo(() => pairs.translation, [pairs.translation]);

    const checkPair = useCallback(async (leftIndex: number, rightIndex: number) => {
        if (isChecking) return;
        setIsChecking(true);
        try {
            const {status} = await checkAnswer(leftWords[leftIndex], rightWords[rightIndex]);
            setCheckStatusPair(status);
            if (status) {
                setMatchedPairs(
                    prev => (
                        prev.some(pair => pair.leftIndex === leftIndex)
                            ? prev
                            : [...prev, {leftIndex, rightIndex}]
                    )
                );
            }
            setTimeout(() => {
                setSelectedLeftIndex(null);
                setSelectedRightIndex(null);
                setCheckStatusPair(null);
            }, 2000);
        } catch (error) {
            setCheckStatusPair(false);
            setTimeout(() => {
                setSelectedLeftIndex(null);
                setSelectedRightIndex(null);
                setCheckStatusPair(null);
            }, 2000);
        } finally {
            setIsChecking(false);
        }
    }, [isChecking, leftWords, rightWords]);

    useEffect(() => {
        if (matchedPairs.length === leftWords.length) {
            errorWrapper(() => (
                newScreen()
            ), "makingPairs_newScreen").then();
        }
    }, [matchedPairs]);

    const handleLeftWordSelect = useCallback((index: number) => {
        if (isChecking) return;
        if (matchedPairs.some(pair => pair.leftIndex === index)) return;
        setSelectedLeftIndex(index);
        setCheckStatusPair(null);
        if (selectedRightIndex !== null) {
            checkPair(index, selectedRightIndex).then();
        }
    }, [isChecking, matchedPairs, selectedRightIndex, checkPair]);

    const handleRightWordSelect = useCallback((index: number) => {
        if (isChecking) return;
        if (matchedPairs.some(pair => pair.rightIndex === index)) return;
        setSelectedRightIndex(index);
        setCheckStatusPair(null);
        if (selectedLeftIndex !== null) {
            checkPair(selectedLeftIndex, index).then();
        }
    }, [isChecking, matchedPairs, selectedLeftIndex, checkPair]);

    const isWordMatchedLeft = useCallback((index: number) => matchedPairs.some(pair => pair.leftIndex === index), [matchedPairs]);
    const isWordMatchedRight = useCallback((index: number) => matchedPairs.some(pair => pair.rightIndex === index), [matchedPairs]);

    const handleClose = useCallback(() => {
        onClose();
        navigate(NAVIGATION.LK);
    }, [navigate]);

    return (
<div className="pt-[45px] sm:pt-[20px] pb-[70px]">
            <button
                className="absolute right-[15px] sm:right-[25px] top-[15px] sm:top-[25px] p-2 cursor-pointer"
                onClick={handleClose}
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>

            <div className={"mt-[20px] w-[90%] sm:w-[80%] md:w-[70%] mx-auto"}>
                <ProgressBar
                    current={matchedPairs.length}
                    total={pairs.text.length}
                    isError={checkStatusPair === false}
                />
            </div>

            <div className="mt-[20px] flex flex-col items-center gap-[20px] sm:gap-[30px]">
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
                        <div className="flex gap-[15px] sm:gap-[30px]">
                            <WordsColumn
                                words={leftWords}
                                isWordMatched={isWordMatchedLeft}
                                selectedIndex={selectedLeftIndex}
                                checkStatusPair={checkStatusPair}
                                handleWordSelect={handleLeftWordSelect}
                                isChecking={isChecking}
                            />

                            <WordsColumn
                                words={rightWords}
                                isWordMatched={isWordMatchedRight}
                                selectedIndex={selectedRightIndex}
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
