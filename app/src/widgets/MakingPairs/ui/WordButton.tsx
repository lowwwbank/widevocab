import type {FC} from "react";
import {cn} from "@heroui/react";

interface WordButtonProps {
    word: string;
    index: number;
    isWordMatched: (index: number) => boolean;
    selectedIndex: number | null;
    checkStatusPair: boolean | null;
    handleWordSelect: (index: number) => void;
    isChecking: boolean;
}

export const WordButton: FC<WordButtonProps> = (
    {
        word,
        index,
        isWordMatched,
        selectedIndex,
        checkStatusPair,
        handleWordSelect,
        isChecking
    }
) => {
    const isMatched = isWordMatched(index);
    const isSelected = selectedIndex === index;

    return (
        <button
            key={index}
            className={cn(
                "w-full sm:w-[180px] md:w-[219px] min-h-[52px] sm:min-h-[62px] px-3 py-2 rounded-[10px] border flex items-center justify-center transition-colors active:scale-95",
                {
                    "border-[#43A047] bg-[#43A047] cursor-default": isMatched,
                    "border-[#d1d1d1] bg-[#d1d1d1]/10": isSelected && !isMatched && checkStatusPair === null,
                    "border-[#43A047] bg-[#43A047]": isSelected && !isMatched && checkStatusPair === true,
                    "border-[#FF6F61] bg-[#FF6F61]": isSelected && !isMatched && checkStatusPair === false,
                    "border-[#d1d1d1] hover:bg-[#d1d1d1]/5": !isMatched && !isSelected,
                    "opacity-50": !isMatched && !isSelected && selectedIndex !== null,
                    "cursor-pointer": !isMatched,
                }
            )}
            onClick={() => !isMatched && handleWordSelect(index)}
            disabled={isMatched || isChecking}
        >
            <span className="text-[14px] sm:text-[16px] text-white font-normal text-center whitespace-normal break-words leading-[1.15]">
                {word}
            </span>
        </button>
    );
};
