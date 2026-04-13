import {type FC, memo} from "react";
import {WordButton} from "./WordButton";

interface WordsColumnProps {
    words: string[];
    isWordMatched: (index: number) => boolean;
    selectedIndex: number | null;
    checkStatusPair: boolean | null;
    handleWordSelect: (index: number) => void;
    isChecking: boolean;
}


const WordsColumnComponent: FC<WordsColumnProps> = ({
    words,
    isWordMatched,
    selectedIndex,
    checkStatusPair,
    handleWordSelect,
    isChecking
}) => {
    return (
        <div className="flex-1 sm:flex-none flex flex-col gap-[12px] sm:gap-[20px]">
            {words.map((word, index) => (
                <WordButton
                    key={index}
                    word={word}
                    index={index}
                    isWordMatched={isWordMatched}
                    selectedIndex={selectedIndex}
                    checkStatusPair={checkStatusPair}
                    handleWordSelect={handleWordSelect}
                    isChecking={isChecking}
                />
            ))}
        </div>
    );
};
export const WordsColumn = memo(WordsColumnComponent);
