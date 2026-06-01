import {cn} from "@heroui/react";
import {useState, useEffect} from "react";
import {observer} from "mobx-react-lite";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {tPlural} from "@/shared/utils/plural";
import {useTranslate} from "@/shared/hooks";
import {useDictionary, useErrors} from "@/shared/hooks";
import type {IWordItem} from "@/entities/stores";
import {ListWords} from "./ListWords";
import {SelectWords} from "./SelectWords";
import {Button} from "@/shared/ui";

export const PersonalDictionary = observer(() => {
    const {translation, currentLang} = useTranslate();
    const {getWords, deleteWord, updateDictionaryWords, setOffset, nextPage, total, words} = useDictionary();
    const {errorWrapper, handlerError} = useErrors();
    const navigate = useNavigate();
    const [clickedChooseButton, setClickedChooseButton] = useState<boolean>(false);
    const [checkedWords, setCheckedWords] = useState<IWordItem[]>([]);
    const [isCheckAll, setIsCheckAll] = useState(false);
    const [error, setError] = useState(false);

    const handleCheckAll = () => {
        const next = !isCheckAll;
        setIsCheckAll(next);
        setCheckedWords(next ? (words ?? []) : []);
    }

    const handleDelete = async () => {
        setError(false);
        for (const checkedWord of checkedWords) {
            if (!checkedWord?.wordId) continue;
            await errorWrapper(() => deleteWord(checkedWord.wordId), "PersonalDictionary_bulkDelete");
        }
        setOffset(0);
        await errorWrapper(() => updateDictionaryWords(), "PersonalDictionary_bulkDelete");
        setCheckedWords([]);
        setIsCheckAll(false);
    }
    const handlerLoadMore = async () => {
        await nextPage();
    }

    useEffect(() => {
        getWords().then();
    }, []);

    useEffect(() => {
        return handlerError((err) => {
            if (err.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                setError(true);
            }
        }, ["PersonalDictionary_bulkDelete"]);
    }, []);

    useEffect(() => {
        if (!clickedChooseButton) setError(false);
    }, [clickedChooseButton]);

    return (
        <article className={cn(
            "w-full lg:w-3/5 min-h-full rounded-[12px] sm:rounded-[20px]",
            "bg-[#303030] p-4 sm:p-[25px] md:p-[30px] lg:m-[25px]"
        )}>
            <div className="flex flex-col h-full">
                <h1 className={cn(
                    "text-white font-medium",
                    "text-[18px] sm:text-[20px] md:text-[22px]",
                    "mb-[15px] sm:mb-[20px]"
                )}>
                    {translation["widget.PersonalDictionary.title"]}
                </h1>

                <div className={cn(
                    "h-[1px] bg-[#656565] opacity-70",
                    "my-[15px] sm:my-[20px]",
                    clickedChooseButton && "mb-[15px] sm:mb-[20px]"
                )}/>

                <div className="flex flex-col">
                    <SelectWords
                        isCheckAll={isCheckAll}
                        clickedChooseButton={clickedChooseButton}
                        setClickedChooseButton={setClickedChooseButton}
                        handleCheckAll={handleCheckAll}
                        hasSelectedItems={checkedWords.length > 0}
                        handleDelete={handleDelete}
                    />

                    <div className={cn(
                        "h-[1px] bg-[#656565] opacity-70",
                        "mt-[15px] sm:mt-[20px]",
                        clickedChooseButton && "mb-[15px] sm:mb-[20px]"
                    )}/>
                </div>

                {error && (
                    <div className={"text-[#FF6F61] text-[12px] py-[5px]"}>{translation["widget.PersonalDictionary.popup.delete.error"]}</div>
                )}

                <div className={cn(
                    "text-[#606060]",
                    "text-[12px] sm:text-[14px]",
                    "mt-[10px] mb-[15px] sm:mb-[20px]"
                )}>
                    {tPlural(translation, currentLang, "widget.PersonalDictionary.wordsCount", total ?? 0)}
                </div>

                <div className="flex-1 flex flex-col gap-[15px] sm:gap-[20px] overflow-y-auto max-h-[370px] pr-2 scrollbar scrollbar-thumb-[#1D1A1A]">
                    <ListWords
                        clickedChooseButton={clickedChooseButton}
                        setCheckedWords={setCheckedWords}
                        checkedWords={checkedWords}
                        setIsCheckAll={setIsCheckAll}
                    />
                </div>
                {total !== words?.length && (
                    <div className="flex justify-center pt-[30px]">
                        <Button
                            text={translation["widget.PersonalDictionary.showMore"]}
                            variant={"outlined"}
                            className={"w-full"}
                            onClick={handlerLoadMore}
                        />
                    </div>
                )}
            </div>
        </article>
    );
});