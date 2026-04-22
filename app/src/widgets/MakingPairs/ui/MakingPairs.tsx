import {useNavigate} from "react-router-dom";
import {type FC, useCallback, useState, useMemo, useEffect} from "react";
import {NAVIGATION} from "@/const";
import type {IStudyScreenMakePairs} from "@/entities/stores";
import {useAllStore, useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {CloseIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {playInlineAudio} from "@/shared/utils/sound";
import {WordsColumn} from "./WordsColumn";

interface IScreenProps {
    props: IStudyScreenMakePairs;
    checkAnswer: (wordId: number, translation: string) => Promise<{ status: boolean; }>;
    onClose: () => void;
    mainStore: "studyStore" | "studyRepeatStore";
}

export const MakingPairs: FC<IScreenProps> = ({props, checkAnswer, mainStore, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const {newScreen} = useAllStore(mainStore);
    const {errorWrapper} = useErrors();
    const {pairs} = props;

    const [selectedLeftIndex, setSelectedLeftIndex] = useState<number | null>(null);
    const [selectedRightIndex, setSelectedRightIndex] = useState<number | null>(null);
    const [checkStatusPair, setCheckStatusPair] = useState<boolean | null>(null);
    const [matchedPairs, setMatchedPairs] = useState<Array<{ leftIndex: number, rightIndex: number }>>([]);
    const [isChecking, setIsChecking] = useState(false);

    const leftWords = useMemo(() => pairs.words.map(w => w.text), [pairs.words]);
    const leftWordIds = useMemo(() => pairs.words.map(w => w.wordId), [pairs.words]);
    const rightWords = useMemo(() => pairs.translation, [pairs.translation]);

    const checkPair = useCallback(async (leftIndex: number, rightIndex: number) => {
        if (isChecking) return;
        setIsChecking(true);
        try {
            const {status} = await checkAnswer(leftWordIds[leftIndex], rightWords[rightIndex]);
            setCheckStatusPair(status);
            if (status) {
                const word = pairs.words[leftIndex];
                playInlineAudio(word.audio, word.text, profile?.studyLanguage ?? "en");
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
                setIsChecking(false);
            }, 1000);
        } catch (error) {
            setCheckStatusPair(false);
            setTimeout(() => {
                setSelectedLeftIndex(null);
                setSelectedRightIndex(null);
                setCheckStatusPair(null);
                setIsChecking(false);
            }, 1000);
        }
    }, [isChecking, leftWordIds, rightWords, pairs.words, profile?.studyLanguage]);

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
<div className="pt-[45px] sm:pt-[20px] pb-[30px]">
            <button
                className="absolute right-[15px] sm:right-[25px] top-[15px] sm:top-[25px] p-2 cursor-pointer"
                onClick={handleClose}
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>

            <div className={"mt-[20px] w-[90%] sm:w-[80%] md:w-[70%] mx-auto"}>
                <ProgressBar
                    current={matchedPairs.length}
                    total={pairs.words.length}
                    isError={checkStatusPair === false}
                />
            </div>

            <div className="mt-[20px] flex flex-col items-center gap-[20px] sm:gap-[30px]">
                <span className="text-[#d1d1d1] text-[18px] leading-[1.2]">
                    {checkStatusPair === null
                        ? translation["widget.MakingPairs.title"]
                        : checkStatusPair
                            ? (<span className={"text-[#43A047]"}>{translation["common.correct"]}</span>)
                            : (<span className={"text-[#FF6F61]"}>{translation["common.error"]}</span>)
                    }
                </span>
                <div className="flex gap-[15px] sm:gap-[30px] w-[90%] sm:w-[80%] md:w-[70%] mx-auto justify-center">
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
    );
}
