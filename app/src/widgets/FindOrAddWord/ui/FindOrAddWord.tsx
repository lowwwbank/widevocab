import {useNavigate} from "react-router-dom";
import {useCallback, useEffect, useState} from "react";
import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {NAVIGATION} from "@/const";
import {useDebounceCallback, useDictionary, useErrors, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import type {IWorldSearch} from "@/entities/stores";
import {StateIcon} from "./StateIcon";
import {CloseIcon} from "@/shared/icons";
import {Spinner} from "@/shared/ui";

export const FindOrAddWord = observer(() => {
    const [inputValue, setInputValue] = useState("");
    const {translation} = useTranslate();
    const navigate = useNavigate();
    const {updateDictionaryWords, setOffset} = useDictionary();
    const {errorWrapper, handlerError} = useErrors();
    const [words, setWords] = useState<IWorldSearch[] | undefined>();
    const [error, setError] = useState<string>("");
    const [isAddTransition, setIsAddTransition] = useState(false);
    const [newTransition, setNewTransition] = useState("");
    const [addingWords, setAddingWords] = useState<Set<string>>(new Set());
    const [isAddingTransition, setIsAddingTransition] = useState(false);

    const handleSearch = async (value: string) => {
        setError("");
        setNewTransition("");
        setIsAddTransition(false);
        if (value === "") {
            return setWords(undefined);
        }
        const result = await errorWrapper(() => (
            apiService.words.search(value)
        ), "word_search_findOrAddWord");
        setWords(result?.listWords || []);
    };

    const debouncedSearch = useDebounceCallback(handleSearch, 500);
    const inputChangeHandler = (e: string) => {
        setInputValue(e);
        debouncedSearch(e);
    }

    const handlerClickNew = useCallback(async (item: IWorldSearch) => {
        if (addingWords.has(item.word)) return;
        setAddingWords(prev => {
            const next = new Set(prev);
            next.add(item.word);
            return next;
        });
        try {
            const response = await errorWrapper(() => (
                apiService.words.addStudy(item.word, item.translation)
            ), "add_study_words");
            if (!response?.ok) return;
            await errorWrapper(async () => {
                await handleSearch(inputValue);
                setOffset(0);
                await updateDictionaryWords();
            }, "add_study_words");
        } finally {
            setAddingWords(prev => {
                const next = new Set(prev);
                next.delete(item.word);
                return next;
            });
        }
    }, [addingWords, inputValue]);

    const handlerAddTransition = () => {
        setIsAddTransition(true);
    }

    const handleCancelTransition = () => {
        setIsAddTransition(false);
        setNewTransition("");
    }

    const handleEnterPressTransition = useCallback(async (key: string) => {
        if (key === "Escape") {
            return handleCancelTransition();
        }
        if (key !== "Enter" || isAddingTransition) return;
        setIsAddingTransition(true);
        try {
            await errorWrapper(() => (
                apiService.words.addTranslate(inputValue, newTransition)
            ), "add_transition_findOrAddWord");
            setOffset(0);
            await updateDictionaryWords();
            await handleSearch(inputValue);
            setNewTransition("");
            setIsAddTransition(false);
        } finally {
            setIsAddingTransition(false);
        }
    }, [inputValue, newTransition, isAddingTransition]);

    useEffect(() => {
        return handlerError((error) => {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                setError(error.message);
            }
        }, ["word_search_findOrAddWord", "add_transition_findOrAddWord", "add_study_words"]);
    }, []);

    return (
        <article className={cn(
            "w-full lg:w-2/5 flex flex-col bg-[#292929] rounded-[12px] sm:rounded-[20px]",
            "p-4 sm:p-[25px] md:p-[30px] min-h-0 sm:min-h-[688px]"
        )}>
            <h1 className={cn(
                "text-white font-medium",
                "text-[18px] sm:text-[20px] md:text-[22px]",
                "mb-[15px] sm:mb-[20px]"
            )}>
                {translation["widget.FindOrAddWord.title"]}
            </h1>
            <div className="flex flex-col gap-[15px] w-full">
                <div className="flex flex-col gap-[10px] w-full">
                    <div className={cn(
                        "relative flex items-center w-full",
                        "border border-[#656565] rounded-[10px]",
                        "transition-colors duration-200 hover:border-white"
                    )}>
                        <input
                            type="text"
                            placeholder={translation["widget.FindOrAddWord.field.word"]}
                            value={inputValue}
                            onChange={(e) => inputChangeHandler(e.target.value)}
                            className={cn(
                                "w-full outline-none bg-transparent",
                                "px-[10px] py-[10px] sm:py-[12px]",
                                "text-[14px] sm:text-[16px] font-normal",
                                "text-white placeholder:text-[#606060]"
                            )}
                        />
                        {inputValue.length > 0 && (
                            <button
                                onClick={() => inputChangeHandler("")}
                                className={cn(
                                    "absolute right-[14px] top-1/2 -translate-y-1/2",
                                    "cursor-pointer h-[42px] w-[14px]"
                                )}
                            >
                                <CloseIcon className={"text-[#A09A9A]"} size={9}/>
                            </button>
                        )}
                    </div>
                    {isAddTransition ? (
                        <div className={"flex flex-col gap-[5px]"}>
                            <div className={cn(
                                "text-[#706E6E]",
                                "text-[12px] sm:text-[14px]",
                                "py-[5px] sm:py-[10px]"
                            )}>
                                {translation["widget.FindOrAddWord.enterTranslation"] || "Введите перевод"}
                            </div>
                            <div className={"flex items-center gap-[10px] border-b border-[#656565] pb-[5px]"}>
                                <input
                                    className={cn(
                                        "flex-1 focus:outline-none text-white bg-transparent",
                                        "text-[14px] sm:text-[16px]",
                                        "disabled:opacity-60"
                                    )}
                                    value={newTransition}
                                    onChange={(e) => setNewTransition(e.target.value)}
                                    autoFocus={true}
                                    disabled={isAddingTransition}
                                    onKeyDown={(e) => handleEnterPressTransition(e.key)}
                                />
                                {isAddingTransition && (
                                    <Spinner size={16} className={"text-[#F96443]"}/>
                                )}
                            </div>
                        </div>
                    ) : (
                        <div className={"flex flex-col gap-[10px]"}>
                            <p className={cn(
                                "text-[#A5A5A5]",
                                "text-[12px] sm:text-[14px] font-normal"
                            )}>
                                {translation["widget.FindOrAddWord.resultSearch"]}
                            </p>
                            {words?.length === 0 && (
                                <div className={cn(
                                    "py-[5px] text-white",
                                    "text-[14px] sm:text-[16px]"
                                )}>
                                    {translation["widget.FindOrAddWord.notFound"] || "Не найдено"}
                                </div>
                            )}
                            <button
                                className={cn(
                                    "flex items-center rounded-[10px]",
                                    "hover:bg-opacity-90 transition-all",
                                    "text-[14px] sm:text-[16px]",
                                    inputValue === "" ? "text-[#A5A5A5]" : "text-white cursor-pointer"
                                )}
                                onClick={() => inputValue !== "" && handlerAddTransition()}
                            >
                                {translation["widget.FindOrAddWord.addTranslation"]} +
                            </button>
                        </div>
                    )}
                </div>
                {error && (
                    <div className={"text-[#FF6F61] text-[14px]"}>
                        {error}
                    </div>
                )}
                <div className={"flex flex-col gap-y-[15px]"}>
                    {words?.map((item, index) => {
                        const isAdding = addingWords.has(item.word);
                        return (
                            <div
                                key={index}
                                className={cn(
                                    "flex justify-between transition-opacity",
                                    isAdding && "opacity-60 pointer-events-none"
                                )}
                            >
                                <div>
                                    <div className={"text-[#F3F3F3] text-[14px] sm:text-[16px]"}>
                                        {item.word}
                                    </div>
                                    <div className={"text-[#B2A7A7] text-[12px] sm:text-[14px]"}>
                                        {item.translation}
                                    </div>
                                </div>
                                <div className={"flex items-center"}>
                                    <StateIcon
                                        onClickNew={() => handlerClickNew(item)}
                                        state={item.state}
                                        isLoading={isAdding}
                                    />
                                </div>
                            </div>
                        );
                    })}
                </div>
            </div>
        </article>
    );
});