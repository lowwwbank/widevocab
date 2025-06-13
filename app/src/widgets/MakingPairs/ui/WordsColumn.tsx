import {type FC, memo} from "react";
import {WordButton} from "./WordButton";

interface WordsColumnProps {
    words: string[];
    isWordMatched: (word: string) => boolean;
    selectedWord: string | null;
    checkStatusPair: boolean | null;
    handleWordSelect: (word: string) => void;
    isChecking: boolean;
}


const WordsColumnComponent: FC<WordsColumnProps> = ({
    words,
    isWordMatched,
    selectedWord,
    checkStatusPair,
    handleWordSelect,
    isChecking
}) => {
    return (
        <div className="flex flex-col gap-[20px]">
            {words.map((word, index) => (
                <WordButton
                    key={index}
                    word={word}
                    index={index}
                    isWordMatched={isWordMatched}
                    selectedWord={selectedWord}
                    checkStatusPair={checkStatusPair}
                    handleWordSelect={handleWordSelect}
                    isChecking={isChecking}
                />
            ))}
        </div>
    );
};
export const WordsColumn = memo(WordsColumnComponent);