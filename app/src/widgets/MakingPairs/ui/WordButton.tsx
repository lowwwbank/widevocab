import type {FC} from "react";
import {cn} from "@heroui/react";

interface WordButtonProps {
    word: string;
    index: number;
    isWordMatched: (word: string) => boolean;
    selectedWord: string | null;
    checkStatusPair: boolean | null;
    handleWordSelect: (word: string) => void;
    isChecking: boolean;
}

export const WordButton: FC<WordButtonProps> = (
    {
        word,
        index,
        isWordMatched,
        selectedWord,
        checkStatusPair,
        handleWordSelect,
        isChecking
    }
) => {
    const isMatched = isWordMatched(word);
    const isSelected = selectedWord === word;

    return (
        <button
            key={index}
            className={cn(
                "w-[219px] h-[62px] rounded-[10px] border flex items-center justify-center",
                {
                    "border-[#43A047] bg-[#43A047] cursor-default": isMatched,
                    "border-[#d1d1d1] bg-[#d1d1d1]/10": isSelected && !isMatched && checkStatusPair === null,
                    "border-[#43A047] bg-[#43A047]": isSelected && !isMatched && checkStatusPair === true,
                    "border-[#FF6F61] bg-[#FF6F61]": isSelected && !isMatched && checkStatusPair === false,
                    "border-[#d1d1d1]": !isMatched && !isSelected,
                    "opacity-50": !isMatched && !isSelected && selectedWord,
                    "cursor-pointer": !isMatched,
                }
            )}
            onClick={() => !isMatched && handleWordSelect(word)}
            disabled={isMatched || isChecking}
        >
            <span className="text-[16px] text-white font-normal">
                {word}
            </span>
        </button>
    );
};