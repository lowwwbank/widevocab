import cn from "clsx";
import {useState, type FC} from "react";
import {observer} from "mobx-react-lite";
import {CircleCheckBigIcon, CircleDotIcon, RefreshCcwIcon, SettingsIcon} from "@/shared/icons";
import {DeleteIcon, CheckIcon} from "@/shared/icons";
import {useStudyStatus, useTranslate} from "@/shared/hooks";
import {replacePlaceholders} from "@/shared/utils/template";
import {WordCard} from "./Modal/WordCard";
import {Sort} from "./Sort";

interface IWordItem {
    russian: string;
    english: string;
    status: "learned" | "learning" | "new";
}

const words: IWordItem[] = ([
    {russian: "сожалеть", english: "regret", status: "learned"},
    {russian: "подсказка", english: "hint", status: "learned"},
    {russian: "заимствовать", english: "borrow", status: "learned"},
    {russian: "приправа", english: "seasoning", status: "learned"},
    {russian: "ущерб", english: "damage", status: "learned"},
    {russian: "пушистый", english: "furry", status: "learning"},
    {russian: "необработанный", english: "raw", status: "learning"},
    {russian: "нацеленный", english: "aiming", status: "new"},
    {russian: "прогноз", english: "forecast", status: "new"},
    {russian: "слабый", english: "weak", status: "new"}
]);

export const PersonalDictionary: FC = observer(() => {
    const [showModal, setShowModal] = useState(false);
    const [clickedCard, setClickedCard] = useState<IWordItem | null>(null);
    const [clickedChooseButton, setClickedChooseButton] = useState<boolean>(false);
    const [checkAll, setCheckAll] = useState(false);
    const [checkedWords, setCheckedWords] = useState<IWordItem[]>([]);
    const {translation} = useTranslate();
    const {status} = useStudyStatus();

    const handleCardClick = (word: IWordItem) => {
        setClickedCard(word);
        setShowModal(true);
    }

    const handleCheckWorld = (word: IWordItem) => {
        setCheckAll(false);
        const w = words.find((w) => w.english === word.english);
        if (w) {
            setCheckedWords((prev) => (
                prev.includes(w)
                    ? prev.filter((w) => w !== word)
                    : [...prev, word]
            ));
        }
    }

    const handleCheckAll = () => {
        setCheckAll(!checkAll);
        setCheckedWords(
            checkAll
                ? ([])
                : ([...words])
        );
    }

    return (
        <article className="w-3/5 min-h-full rounded-[20px] bg-[#303030] p-[20px] m-[20px]">
            <div className="flex flex-col">
                <h1 className="text-[20px] text-white font-normal leading-[0.9em]">
                    {translation["widget.PersonalDictionary.title"]}
                </h1>
                <div
                    className={cn("h-[1px] bg-[#656565] opacity-70 mt-[15px] max-sm:mt-[15px]", clickedChooseButton && "mb-[15px] max-sm:mb-0")}></div>
                <div className="flex flex-col">
                    <div className="flex items-center justify-between w-full max-sm:flex-col-reverse">
                        {clickedChooseButton
                            ? (
                                <div className="flex items-center gap-[5px] bg-[#3E3D3D] p-[10px] rounded-[10px]">
                                    <label className="relative cursor-pointer">
                                        <input
                                            type="checkbox"
                                            className="peer hidden"
                                            checked={checkAll}
                                            onChange={handleCheckAll}
                                        />
                                        <div
                                            className="w-[16px] h-[16px] rounded-[5px] border-[1px] border-white flex items-center justify-center"
                                        >
                                            <CheckIcon
                                                size={12}
                                                className={cn("text-white  transition-opacity duration-200", checkAll ? "opacity-100" : "opacity-0")}
                                            />
                                        </div>
                                    </label>
                                    <p className="text-[16px] text-white">Выбрать все</p>
                                    <DeleteIcon color="white" size={15}/>
                                </div>
                            )
                            : (
                                <div className="flex items-center gap-[5px] cursor-pointer"
                                     onClick={() => setClickedChooseButton(true)}>
                                    <SettingsIcon color="white"/>
                                    <span className="text-white text-[16px]">
                                        {translation["widget.PersonalDictionary.selectWord"]}
                                    </span>
                                </div>
                            )}

                        <Sort/>
                    </div>
                    <div className={cn("h-[1px] bg-[#656565] opacity-70 max-sm:mt-[15px]", clickedChooseButton && "mt-[15px]")}></div>
                </div>

                <span className="text-[#606060] text-[12px] leading-[0.9em] tracking-[-1.1%] mt-[15px] mb-[15px]">
                    {replacePlaceholders(translation["widget.PersonalDictionary.wordsCount"], {count: status?.inDictionary})}

                </span>

                <div className="flex flex-col gap-[20px]">
                    {words.map((word, index) => (
                        <div key={index} className="flex flex-col gap-[10px]">
                            <div className="flex flex-row gap-[10px] justify-between">
                                {clickedChooseButton && (
                                    <label className="relative cursor-pointer flex items-center">
                                        <input
                                            type="checkbox"
                                            className="peer hidden"
                                            checked={checkedWords.includes(word)}
                                            onChange={() => handleCheckWorld(word)}
                                        />
                                        <div
                                            className="w-[14px] h-[14px] rounded-[2px] border-[1px] border-white flex items-center justify-center">
                                            <CheckIcon size={12}
                                                       className={cn("text-white  transition-opacity duration-200", checkedWords.includes(word) ? "opacity-100" : "opacity-0")}/>
                                        </div>
                                    </label>
                                )}
                                <div className="flex items-center gap-[7px]" onClick={() => handleCardClick(word)}>
                                    <span className="text-white text-[16px]">{word.english}</span>
                                    {word.status === "learned" && (<CircleCheckBigIcon/>)}
                                    {word.status === "learning" && (<RefreshCcwIcon/>)}
                                    {word.status === "new" && (<CircleDotIcon/>)}
                                </div>
                                <div className="w-full border-dashed border-b border-[#515151]"></div>
                                <span className="text-[#E4E4E4] text-[16px]">{word.russian}</span>
                            </div>
                        </div>
                    ))}
                </div>

                <button
                    className="mt-[30px] flex items-center justify-center gap-[10px] py-[10px] border border-[#656565] rounded-[10px]">
                    <span className="text-white text-[16px]">{translation['widget.PersonalDictionary.showMore']}</span>
                </button>

                {showModal && (
                    <WordCard
                        isOpen={showModal}
                        word={clickedCard}
                        onClose={() => setShowModal(false)}
                    />
                )}
            </div>
        </article>
    );
});
