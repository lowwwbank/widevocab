import {type FC, useState} from "react";
import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {useDictionary} from "@/shared/hooks";
import {CheckIcon, CircleCheckBigIcon, CircleDotIcon, RefreshCcwIcon} from "@/shared/icons";
import type {IWordItem} from "@/entities/stores";
import {WordCard} from "./Modal";

interface IProps {
    clickedChooseButton: boolean;
    checkedWords: IWordItem[];
    setCheckedWords: (items: any) => void;
    setIsCheckAll: (item: boolean) => void;
}

export const ListWords: FC<IProps> = observer((
    {
        clickedChooseButton,
        checkedWords,
        setCheckedWords,
        setIsCheckAll
    }
) => {
    const {words} = useDictionary();
    const [showModal, setShowModal] = useState(false);
    const [clickedCard, setClickedCard] = useState<IWordItem | null>(null);

    const handleCardClick = (word: IWordItem) => {
        setClickedCard(word);
        setShowModal(true);
    }

    const isSameWord = (a: IWordItem, b: IWordItem) =>
        a.wordId === b.wordId;

    const handleCheckWorld = (word: IWordItem) => {
        if (!words) return;
        setIsCheckAll(false);
        setCheckedWords((prev: IWordItem[]) => {
            const isSelected = prev.some((w) => isSameWord(w, word));
            return isSelected
                ? prev.filter((w) => !isSameWord(w, word))
                : [...prev, word];
        });
    }

    return (
        <>
            {words?.map((word) => (
                <div key={word.wordId} className="flex flex-col gap-[10px] max-h-[220px]">
                    <div className="flex flex-row gap-[10px] justify-between items-center">
                        {clickedChooseButton && (
                            <label className="relative cursor-pointer flex items-center">
                                <input
                                    type="checkbox"
                                    className="peer hidden"
                                    checked={checkedWords.some((w) => isSameWord(w, word))}
                                    onChange={() => handleCheckWorld(word)}
                                />
                                <div className={cn(
                                    "w-[14px] h-[14px] rounded-[2px]",
                                    "border border-white flex items-center justify-center"
                                )}>
                                    <CheckIcon
                                        size={12}
                                        className={cn(
                                            "text-white transition-opacity duration-200",
                                            checkedWords.some((w) => isSameWord(w, word)) ? "opacity-100" : "opacity-0"
                                        )}
                                    />
                                </div>
                            </label>
                        )}
                        <div
                            className="flex items-center gap-[7px] cursor-pointer"
                            onClick={() => handleCardClick(word)}
                        >
                            <div className="text-white text-[14px] sm:text-[16px]">
                                {word.langTo}
                            </div>
                            {word.status === "learned" && (<CircleCheckBigIcon size={16}/>)}
                            {word.status === "learning" && (<RefreshCcwIcon size={16}/>)}
                            {word.status === "new" && (<CircleDotIcon size={16}/>)}
                        </div>
                        <div className="w-full border-dashed border-b border-[#515151]"></div>
                        <div className="text-[#E4E4E4] text-[14px] sm:text-[16px]">
                            {word.langFrom}
                        </div>
                    </div>
                </div>
            ))}
            {showModal && (
                <WordCard
                    isOpen={showModal}
                    word={clickedCard}
                    onClose={() => setShowModal(false)}
                />
            )}
        </>

    )
});