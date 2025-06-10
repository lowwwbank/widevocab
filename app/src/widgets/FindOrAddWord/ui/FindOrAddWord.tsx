import {useNavigate} from "react-router-dom";
import {isAxiosError} from "axios";
import {useCallback, useEffect, useRef, useState} from "react";
import {cn} from "@heroui/react";
import {NAVIGATION} from "@/const";
import {useDebounceCallback, useErrors, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import type {IAlarmError, IWorldSearch} from "@/entities/stores";
import {StateIcon} from "./StateIcon";
import {CloseIcon} from "@/shared/icons";

export const FindOrAddWord = () => {
    const [inputValue, setInputValue] = useState("");
    const {translation} = useTranslate();
    const navigate = useNavigate();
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
        console.log({e})
        setInputValue(e);
        debouncedSearch(e);
    }

    const handlerClickNew = (item: IWorldSearch) => async () => {
        const response = await apiService.words.addStudy(item.word);
        if (response.ok) {
            try {
                await handleSearch(inputValue);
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
            console.log("actionError", {error})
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
        <article className="w-2/5 min-h-full flex flex-col p-[25px]">
            <h1 className="mb-[15px] text-[20px] font-normal leading-[0.9em] text-white font-roboto">
                {translation["widget.FindOrAddWord.title"]}
            </h1>
            <div className="flex flex-col gap-[15px] w-full">
                <div className="flex flex-col gap-[10px] w-full">
                    <div
                        className="relative flex items-center w-full border border-[#656565] transition-colors duration-200 hover:border-white rounded-[10px] "
                    >
                        <input
                            type="text"
                            placeholder={translation["widget.FindOrAddWord.field.word"]}
                            value={inputValue}
                            onChange={(e) => inputChangeHandler(e.target.value)}
                            className={cn(
                                "text-[14px] font-normal leading-[0.9em] font-roboto tracking-[-0.02em] w-full outline-none bg-transparent px-[10px] py-[12px]",
                                inputValue === "" ? "text-[#606060]" : "text-white"
                            )}
                        />
                        {(inputValue.length) > 0 && (
                            <button
                                onChange={() => inputChangeHandler("")}
                                className={"absolute right-[14px] top-1/2 -translate-y-1/2 cursor-pointer z-50 h-[42px] w-[14px]"}
                            >
                                <CloseIcon className={"text-[#A09A9A]"} size={9}   />
                            </button>
                        )}

                    </div>
                    <div className={cn({"hidden": !isAddTransition})}>
                        <div className={"text-[#706E6E] text-[12px] leading-[.9] -tracking-[1.1%] py-[10px]"}>
                            {translation["widget.FindOrAddWord.enterTranslation"] || "Введите перевод"}
                        </div>
                        <input
                            className={"focus:outline-none text-white"}
                            value={newTransition}
                            onChange={(e) => setNewTransition(e.target.value)}
                            ref={currentFieldTransition}
                            onKeyDown={(e) => handleEnterPressTransition(e.key)}
                        />

                    </div>
                    <div className={cn(isAddTransition ? "hidden" : "flex", " flex-col gap-[10px]")}>
                        <p className={"text-[12px] font-normal leading-[0.9em] text-[#A5A5A5] font-roboto tracking-[-0.011em]"}>
                            {translation["widget.FindOrAddWord.resultSearch"]}
                        </p>
                        {(words?.length === 0) && (
                            <div className={"py-[5px] text-[16px] leading-[1.2] font-normal text-[#FFFFFF]"}>
                                {translation["widget.FindOrAddWord.notFound"] || "Не найдено"}
                            </div>
                        )}
                        <button
                            className="flex items-center rounded-[10px] hover:bg-opacity-90 transition-all"
                            onClick={() => inputValue !== "" && handlerAddTransition()}
                        >
                            <div
                                className={cn(
                                    "text-[16px] font-normal leading-[19px] text-[#A5A5A5] font-roboto",
                                    inputValue === ""
                                        ? "text-[#A5A5A5]"
                                        : "text-white cursor-pointer"
                                )}
                            >
                                {translation["widget.FindOrAddWord.addTranslation"]} +
                            </div>
                        </button>
                    </div>

                </div>

                {(error) && (
                    <div className={"text-[#FF6F61]"}>
                        {error}
                    </div>
                )}
                <div className={"flex flex-col gap-y-[15px]"}>
                    {words?.map((item, index) => (
                        <div key={index} className={"flex justify-between"}>
                            <div>
                                <div className={"text-[#F3F3F3] text-[16px] leading-[1.2]"}>
                                    {item.word}
                                </div>
                                <div className={"text-[#B2A7A7] text-[14px] leading-[.9]"}>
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