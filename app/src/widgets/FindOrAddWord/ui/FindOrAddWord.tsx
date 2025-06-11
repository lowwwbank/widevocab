import {useNavigate} from "react-router-dom";
import {isAxiosError} from "axios";
import {useCallback, useEffect, useRef, useState} from "react";
import {cn} from "@heroui/react";
import {NAVIGATION} from "@/const";
import {useDebounceCallback, useDictionary, useErrors, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import type {IAlarmError, IWorldSearch} from "@/entities/stores";
import {StateIcon} from "./StateIcon";
import {CloseIcon} from "@/shared/icons";

export const FindOrAddWord = () => {
    const [inputValue, setInputValue] = useState("");
    const {translation} = useTranslate();
    const navigate = useNavigate();
    const {updateDictionaryWords} = useDictionary();
    const {addError, subscribeError, unsubscribeError} = useErrors();
    const [words, setWords] = useState<IWorldSearch[] | undefined>();
    const [error, setError] = useState<string>("");
    const [isAddTransition, setIsAddTransition] = useState(false);
    const [newTransition, setNewTransition] = useState("");
    const currentFieldTransition = useRef<HTMLInputElement>(null);

    const handleSearch = async (value: string) => {
        setError("");
        setNewTransition("");
        setIsAddTransition(false);
        if (value === "") {
            return setWords([]);
        }
        try {
            const result = await apiService.words.search(value);
            setWords(result?.listWords || []);
        } catch (e: unknown) {
            if (isAxiosError(e)) {
                addError({
                    message: e.message,
                    status: String(e.status),
                    errorType: "word_search_findOrAddWord"
                });
            }
        }
    };


    const debouncedSearch = useDebounceCallback(handleSearch, 500);
    const inputChangeHandler = (e: string) => {
        setInputValue(e);
        debouncedSearch(e);
    }

    const handlerClickNew = (item: IWorldSearch) => async () => {
        const response = await apiService.words.addStudy(item.word);
        if (response.ok) {
            try {
                await handleSearch(inputValue);
                await updateDictionaryWords();
            } catch (e: unknown) {
                if (isAxiosError(e)) {
                    addError({
                        message: e.response?.data.errorMessage || e.message,
                        status: String(e.status),
                        errorType: "add_study_words"
                    });
                }
            }
        }
    }

    const handlerAddTransition = () => {
        if (!currentFieldTransition?.current) return;
        setIsAddTransition(true);
        currentFieldTransition.current.focus();
    }

    const handleCancelTransition = () => {
        setIsAddTransition(false);
        setNewTransition("");
    }
    const handleEnterPressTransition = useCallback(async (key: string) => {
        if (key === "Escape") {
            return handleCancelTransition()
        }
        if (key === "Enter") {
            try {
                await apiService.words.addTranslate(inputValue, newTransition);
            } catch (e: unknown) {
                if (isAxiosError(e)) {
                    addError({
                        message: e.response?.data.errorMessage || e.message,
                        status: String(e.status),
                        errorType: "add_transition_findOrAddWord"
                    });
                }
            }
        }


    }, [inputValue, newTransition]);

    useEffect(() => {
        const actionError = (error: IAlarmError) => {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                setError(error.message);
            }
        }
        const listTypeError = ["word_search_findOrAddWord", "add_transition_findOrAddWord", "add_study_words"];
        listTypeError.forEach((type) => (
            subscribeError("*", actionError, type)
        ));

        return () => {
            listTypeError.forEach((type) => (
                unsubscribeError("*", actionError, type)
            ));
        }
    }, []);

    return (
        <article className={cn(
            "w-full lg:w-2/5 flex flex-col bg-[#292929] rounded-[20px]",
            "pl-0 p-[20px] sm:p-[25px] md:p-[30px] min-h-[688px]"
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
                                onChange={() => inputChangeHandler("")}
                                className={cn(
                                    "absolute right-[14px] top-1/2 -translate-y-1/2",
                                    "cursor-pointer z-50 h-[42px] w-[14px]"
                                )}
                            >
                                <CloseIcon className={"text-[#A09A9A]"} size={9}/>
                            </button>
                        )}
                    </div>
                    <div className={cn(
                        isAddTransition ? "flex" : "hidden",
                        " flex-col gap-[5px]"
                    )}>
                        <div className={cn(
                            "text-[#706E6E]",
                            "text-[12px] sm:text-[14px]",
                            "py-[5px] sm:py-[10px]"
                        )}>
                            {translation["widget.FindOrAddWord.enterTranslation"] || "Введите перевод"}
                        </div>
                        <input
                            className={cn(
                                "focus:outline-none text-white bg-transparent",
                                "border-b border-[#656565] pb-[5px]",
                                "text-[14px] sm:text-[16px]"
                            )}
                            value={newTransition}
                            onChange={(e) => setNewTransition(e.target.value)}
                            ref={currentFieldTransition}
                            onKeyDown={(e) => handleEnterPressTransition(e.key)}
                        />
                    </div>
                    <div className={cn(
                        isAddTransition ? "hidden" : "flex",
                        "flex-col gap-[10px]"
                    )}>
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
                </div>

                {error && (
                    <div className={"text-[#FF6F61] text-[14px]"}>
                        {error}
                    </div>
                )}
                <div className={"flex flex-col gap-y-[15px]"}>
                    {words?.map((item, index) => (
                        <div key={index} className={"flex justify-between"}>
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
                                    onClickNew={handlerClickNew(item)}
                                    state={item.state}
                                />
                            </div>
                        </div>
                    ))}
                </div>
            </div>
        </article>
    );
}