import {isAxiosError} from "axios";
import {useNavigate} from "react-router-dom";
import {type FC, useCallback, useEffect, useRef, useState} from "react";
import { AnimatePresence, motion } from "framer-motion";
import {NAVIGATION} from "@/const";
import { DeleteIcon, ExitIcon, ListenIcon, PenIcon, RefreshIcon, CheckIcon, CircleDotIcon } from "@/shared/icons";
import {useDictionary, useErrors, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import type {IAlarmError, IWordItem} from "@/entities/stores";
import {replacePlaceholders} from "@/shared/utils/template.ts";

type ModalProps = {
    isOpen: boolean;
    onClose: () => void;
    word: IWordItem | null;
};

export const WordCard: FC<ModalProps> = ({isOpen, onClose, word}) => {
    const {translation} = useTranslate();
    const {deleteWord, updateDictionaryWords} = useDictionary();
    const {addError, subscribeError, unsubscribeError} = useErrors();
    const navigate = useNavigate();
    const [isEditingTranslation, setIsEditingTranslation] = useState(false);
    const [isEditingExample, setIsEditingExample] = useState(false);
    const [exampleText, setExampleText] = useState("");
    const [translationText, setTranslationText] = useState("");
    const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
    const audioRef = useRef<HTMLVideoElement>(null);
    const [error, setError] = useState("");


    useEffect(() => {
        if (isOpen && word) {
            setTranslationText(word.langFrom);
            setExampleText("");
            setIsEditingTranslation(false);
            setIsEditingExample(false);
            setShowDeleteConfirm(false);
        }
    }, [isOpen, word]);

    useEffect(() => {
        document.body.style.overflow = (isOpen ? "hidden" : "auto");
        return () => {
            document.body.style.overflow = "auto";
        };
    }, [isOpen]);

    if (!word) return null;

    const getStatusText = (status: IWordItem["status"]) => {
        switch (status) {
            case "learned":
                return "Выучено";
            case "learning":
                return "Нужно повторить";
            case "new":
                return "Новое";
        }
    };
    const getStatusIcon = (status: IWordItem["status"]) => {
        switch (status) {
            case "learned":
                return (<CheckIcon size={16}/>);
            case "learning":
                return (<RefreshIcon size={16}/>);
            case "new":
                return (<CircleDotIcon size={16}/>);
        }
    };

    const handlePlayAudioSound = async () => {
        if (!audioRef.current) return;
        audioRef.current.currentTime = 0;
        audioRef.current.play().catch((error) => {
            console.error('Audio playback failed:', error);
        });
    }
    const handlerDelete = async () => {
        await deleteWord(word.langTo);
        try {
            setShowDeleteConfirm(false);
            await updateDictionaryWords();
            onClose();
        } catch (e: unknown) {
            console.error({e})
        }
    }
    const handlerSendTransition = useCallback(async () => {
        try {
            await apiService.words.addTranslate(word.langTo, translationText);
            setIsEditingTranslation(false);
        } catch (e: unknown) {
            if (isAxiosError(e)) {
                addError({
                    message: e.response?.data.errorMessage || e.message,
                    status: String(e.status),
                    errorType: "add_transition_Dictionary"
                });
            }
        }
    }, [word, translationText]);

    const handleEnterPressTransition = useCallback(async (key: string) => {
        if (key === "Escape") {
            setIsEditingTranslation(false);
            setTranslationText(word.langFrom);
            return
        }
        if (key === "Enter") {
            await handlerSendTransition();
        }
    }, [word]);

    const handlerAddExample = useCallback(async () => {
        setError("");
        try {
            await apiService.dictionary.addExample(word.langTo, exampleText);
            word.examples = await apiService.dictionary.getExamples(word.langTo);

        } catch (e: unknown) {
            if (isAxiosError(e)) {
                addError({
                    message: e.response?.data.errorMessage || e.message,
                    status: String(e.status),
                    errorType: "add_example_Dictionary"
                });
            }
        }
        setIsEditingTranslation(false);
        setIsEditingExample(false);
        setExampleText("");
    }, [word, exampleText]);

    const handleEnterPressExample = useCallback(async (key: string) => {
        setError("");
        if (key === "Escape") {
            setExampleText("");
            setIsEditingExample(false);
            return;
        }
        if (key === "Enter") {
            await handlerAddExample();
        }
    }, [word]);

    const handlerClickAddExample = () => {
        setIsEditingExample(true);
        setError("");
        setIsEditingTranslation(false);
        setTranslationText(word.langFrom);
    }

    useEffect(() => {
        const actionError = (error: IAlarmError) => {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                setError(error.message);
            }
        }
        const listTypeError = ["add_example_Dictionary", "add_transition_Dictionary"];
        listTypeError.forEach((type) => (
            subscribeError("*", actionError, type)
        ));

        return () => {
            listTypeError.forEach((type) => (
                unsubscribeError("*", actionError, type)
            ));
        }
    }, []);

    const handlerClickEditTranslation = () => {
        setIsEditingTranslation(true);
        setIsEditingExample(false);
        setExampleText("");
    }
    return (
        <AnimatePresence>
            {isOpen && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-50 bg-black/30 flex justify-center items-center"
                    onClick={onClose}
                >
                    <motion.div
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                        transition={{duration: 0.2}}
                        className="relative bg-neutral-900 text-white w-[300px] rounded-xl p-4 shadow-lg"
                        onClick={(e) => e.stopPropagation()}
                    >
                        {!showDeleteConfirm ? (
                            <>
                                <div className="">
                                    <div className="flex flex-row justify-between items-center">
                                        <div onClick={onClose}
                                             className="cursor-pointer text-[#D1D1D1] hover:text-white"
                                        >
                                            <ExitIcon size={12}/>
                                        </div>
                                        <DeleteIcon
                                            size={18}
                                            className="text-[#D1D1D1] cursor-pointer hover:text-white"
                                            onClick={() => setShowDeleteConfirm(true)}
                                        />
                                    </div>
                                    <div className="flex flex-col gap-[5px] w-full">
                                        <div className="flex items-center gap-[5px]">
                                            <h2 className="text-white text-[16px] font-normal font-roboto">{word.langTo}</h2>
                                            <div
                                                className="w-[24px] h-[24px] rounded-full bg-[#515151] cursor-pointer flex items-center justify-center"
                                                onClick={() => handlePlayAudioSound()}
                                            >

                                                <ListenIcon size={12}/>
                                            </div>
                                        </div>
                                        <div className="text-[14px] font-bold leading-[0.9em] text-gray-2">
                                            {word.examples.map((item, index) => (
                                                <p key={index}>{item.text}</p>
                                            ))}
                                        </div>
                                        <video ref={audioRef} className={"hidden"}>
                                            <source
                                                src={`/api/dictionary/word/audio/${word.audioId}`}
                                                type="audio/mpeg"
                                            />
                                        </video>
                                        {isEditingTranslation
                                            ? (
                                                <input
                                                    type="text"
                                                    value={translationText}
                                                    autoFocus={true}
                                                    onChange={(e) => setTranslationText(e.target.value)}
                                                    className="mt-2 w-full bg-transparent rounded px-2 py-1 text-gray-2"
                                                    onKeyDown={(e) => handleEnterPressTransition(e.key)}
                                                />
                                            )
                                            : (
                                                <div
                                                    className="flex items-center gap-[5px]"
                                                >
                                                    <div className="text-gray-2 text-[14px] font-bold">
                                                        {translationText}
                                                    </div>
                                                    <PenIcon
                                                        size={14}
                                                        className="cursor-pointer"
                                                        onClick={handlerClickEditTranslation}
                                                    />
                                                </div>
                                            )}

                                        <div
                                            className="w-full text-[14px] tracking-[-1.1%] rounded-[5px] px-[10px] py-[5px] font-bold flex items-center justify-center gap-[5px] bg-[#3F3F3F]"
                                        >
                                            {getStatusText(word.status)}
                                            {getStatusIcon(word.status)}
                                        </div>
                                        {error && (
                                            <div className={"text-[#FF6F61] text-[12px] py-[5px]"}>{error}</div>
                                        )}
                                        <div>
                                            <p className="text-white font-normal text-[16px] mb-1">
                                                {translation["widget.PersonalDictionary.popup.examplesUse"]}
                                            </p>
                                            <div className={"flex flex-col gap-[5px]"}>
                                                {(word.examples && word.examples.length > 0)
                                                    ? (
                                                        word.examples.map((ex, i) => (
                                                            <p
                                                                key={i}
                                                                className="text-[#FFFFFF] text-[14px] leading-[.9]"
                                                            >
                                                                {ex.text}
                                                            </p>
                                                        ))
                                                    )
                                                    : !isEditingExample && (
                                                    <p className="text-[#606060] text-[12px]">
                                                        {translation["widget.PersonalDictionary.popup.notExamplesUse"]}
                                                    </p>
                                                )}
                                            </div>

                                            {isEditingExample
                                                ? (
                                                    <input
                                                        value={exampleText}
                                                        autoFocus={true}
                                                        onChange={(e) => setExampleText(e.target.value)}
                                                        className="w-full focus:outline-none rounded text-white text-[12px]"
                                                        placeholder={translation["widget.PersonalDictionary.example.input.placeholder"] || "Введите фразу/предложение"}
                                                        onKeyDown={(e) => handleEnterPressExample(e.key)}
                                                    />
                                                )
                                                : (
                                                    <button
                                                        onClick={handlerClickAddExample}
                                                        className="text-white mt-[10px] text-[14px] font-normal cursor-pointer"
                                                    >
                                                        {translation["widget.PersonalDictionary.popup.addExample"]} +
                                                    </button>
                                                )
                                            }
                                        </div>
                                    </div>
                                </div>

                                {(isEditingExample) && (
                                    <button
                                        onClick={() => handlerAddExample()}
                                        className="mt-[15px] h-[30px] w-full bg-[#F96443] hover:bg-[#FF7F50] text-[16px] flex items-center justify-center text-white px-[30px] py-[10px] rounded-[10px]"
                                    >
                                        {translation["widget.PersonalDictionary.button.addExample"] || "Добавить"}
                                    </button>
                                )}
                            </>
                        ) : (
                            <div className="text-center p-[20px]">
                                <div
                                    onClick={onClose}
                                    className="cursor-pointer text-[#D1D1D1] hover:text-white mb-[20px]"
                                >
                                    <ExitIcon size={12}/>
                                </div>
                                <p className="text-[16px] mb-[10px]">
                                    {replacePlaceholders(translation["widget.PersonalDictionary.popup.delete.confirm"], {word: word.langTo})}
                                </p>
                                <div
                                    onClick={handlerDelete}
                                    className="cursor-pointer bg-[#F96443] hover:bg-[#FF7F50] text-[16px] text-white w-full px-[30px] py-[10px] rounded-[10px] mb-2"
                                >
                                    {translation["widget.PersonalDictionary.popup.delete.word"]}
                                </div>
                                <button
                                    className="cursor-pointer bg-transparent border border-[#D1D1D1] w-full px-[30px] py-[10px] rounded-[10px] hover:text-[#FF7F50] hover:border-[#FF7F50]"
                                    onClick={() => setShowDeleteConfirm(false)}
                                >
                                    {translation["widget.PersonalDictionary.popup.delete.cancel"] || "Отмена"}
                                </button>
                            </div>
                        )}
                    </motion.div>
                </motion.div>
            )}
        </AnimatePresence>
    );
};