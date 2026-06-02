import {useNavigate} from "react-router-dom";
import {type FC, useCallback, useEffect, useRef, useState} from "react";
import { AnimatePresence, motion } from "framer-motion";
import {NAVIGATION} from "@/const";
import { DeleteIcon, ExitIcon, ListenIcon, PenIcon, RefreshIcon, CheckIcon, CircleDotIcon } from "@/shared/icons";
import {useDictionary, useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import type {IWordAudio, IWordExample, IWordItem} from "@/entities/stores";
import {replacePlaceholders} from "@/shared/utils/template";
import {playInlineAudio, handlePlaySound, prefetchWordAudio} from "@/shared/utils/sound";
import {ConfirmDeleteExampleModal} from "@/widgets/ConfirmDeleteExampleModal";

type ModalProps = {
    isOpen: boolean;
    onClose: () => void;
    word: IWordItem | null;
};

export const WordCard: FC<ModalProps> = ({isOpen, onClose, word}) => {
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const {deleteWord, updateDictionaryWords, setOffset} = useDictionary();
    const {errorWrapper, handlerError} = useErrors();
    const navigate = useNavigate();
    const [isEditingTranslation, setIsEditingTranslation] = useState(false);
    const [isEditingExample, setIsEditingExample] = useState(false);
    const [exampleText, setExampleText] = useState("");
    const [translationText, setTranslationText] = useState("");
    const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
    const [confirmingExample, setConfirmingExample] = useState<IWordExample | null>(null);
    const [error, setError] = useState("");
    const prefetchedAudio = useRef<IWordAudio | null>(null);

    const studyLanguage = profile?.studyLanguage ?? "en";
    const hasBackendTts = ["en", "ru", "de"].includes(studyLanguage);

    // префетч до клика: playInlineAudio должен стартовать синхронно в жесте (см. prefetchWordAudio)
    useEffect(() => {
        prefetchedAudio.current = null;
        if (!isOpen || !word || !hasBackendTts) return;
        void prefetchWordAudio(word.wordId).then((audio) => {
            prefetchedAudio.current = audio;
        });
    }, [isOpen, word, hasBackendTts]);

    const handlePlayWordAudio = () => {
        if (!word) return;
        if (!hasBackendTts) {
            handlePlaySound(word.langTo, studyLanguage);
            return;
        }
        playInlineAudio(prefetchedAudio.current, word.langTo, studyLanguage);
    };


    useEffect(() => {
        if (isOpen && word) {
            setTranslationText(word.langFrom);
            setExampleText("");
            setIsEditingTranslation(false);
            setIsEditingExample(false);
            setShowDeleteConfirm(false);
            setConfirmingExample(null);
            setError("");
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
                return translation["widget.PersonalDictionary.learned"] || "Выучено";
            case "learning":
                return translation["widget.PersonalDictionary.learning"] || "Нужно повторить";
            case "new":
                return translation["widget.PersonalDictionary.new"] || "Новое";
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

    const handlerDelete = async () => {
        setError("");
        const ok = await errorWrapper(() => (
            deleteWord(word.wordId)
        ), "PersonalDictionary_deleteWord");
        if (!ok) return;
        setShowDeleteConfirm(false);
        onClose();
        setOffset(0);
        await errorWrapper(() => (
            updateDictionaryWords()
        ), "PersonalDictionary_updateDictionaryWords");
    }

    const handleEnterPressTransition = useCallback(async (key: string) => {
        setError("");
        if (key === "Escape") {
            setIsEditingTranslation(false);
            setTranslationText(word.langFrom);
            return
        }
        if (key === "Enter") {
            await errorWrapper(() => (
                apiService.dictionary.changeTranslation(word.wordId, translationText)
            ), "PersonalDictionary_addTransition");
            setIsEditingTranslation(false);
            setOffset(0);
            await updateDictionaryWords();
        }
    }, [word, translationText]);

    const handlerAddExample = useCallback(async () => {
        setError("");
        await errorWrapper(() => (
            apiService.dictionary.addExample(word.wordId, exampleText)
        ), "PersonalDictionary_addExample");
        const response = await errorWrapper(() => (
            apiService.dictionary.getExamples(word.wordId)
        ), "PersonalDictionary_getExample");
        if (response) {
            word.examples = response;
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
    }, [word, handlerAddExample]);

    const handlerClickAddExample = () => {
        setIsEditingExample(true);
        setError("");
        setIsEditingTranslation(false);
        setTranslationText(word.langFrom);
    }

    const handlerDeleteExample = useCallback(async () => {
        if (!confirmingExample) return;
        await errorWrapper(() => (
            apiService.dictionary.deleteExample(word.wordId, confirmingExample.id)
        ), "PersonalDictionary_deleteExample");
        const refreshed = await errorWrapper(() => (
            apiService.dictionary.getExamples(word.wordId)
        ), "PersonalDictionary_getExample");
        if (refreshed) {
            word.examples = refreshed;
        }
        setConfirmingExample(null);
    }, [confirmingExample, word]);

    useEffect(() => {
        return handlerError((err) => {
            if (err.status === "403") {
                navigate(NAVIGATION.AUTH);
                return;
            }
            setError(
                err.errorType === "PersonalDictionary_deleteWord"
                || err.errorType === "PersonalDictionary_updateDictionaryWords"
                    ? (translation["widget.PersonalDictionary.popup.delete.error"] || err.message)
                    : err.message
            );
        }, [
            "PersonalDictionary_deleteWord",
            "PersonalDictionary_updateDictionaryWords",
            "PersonalDictionary_addTransition",
            "PersonalDictionary_addExample",
            "PersonalDictionary_getExample",
            "PersonalDictionary_deleteExample"
        ]);
    }, []);

    const handlerClickEditTranslation = () => {
        setIsEditingTranslation(true);
        setIsEditingExample(false);
        setExampleText("");
    }
    return (
        <>
        <AnimatePresence>
            {isOpen && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-40 bg-black/30 flex justify-center items-center"
                    onClick={onClose}
                >
                    <motion.div
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                        transition={{duration: 0.2}}
                        className="relative bg-neutral-900 text-white w-[calc(100%-32px)] sm:w-[300px] rounded-[12px] sm:rounded-xl p-4 shadow-lg"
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
                                                onClick={handlePlayWordAudio}
                                            >

                                                <ListenIcon size={12}/>
                                            </div>
                                        </div>
                                        {isEditingTranslation
                                            ? (
                                                <form
                                                    className="w-full"
                                                    onSubmit={(e) => {
                                                        e.preventDefault();
                                                        handleEnterPressTransition("Enter");
                                                    }}
                                                >
                                                    <input
                                                        type="text"
                                                        value={translationText}
                                                        autoFocus={true}
                                                        enterKeyHint="done"
                                                        onChange={(e) => setTranslationText(e.target.value)}
                                                        className="mt-2 w-full bg-transparent rounded px-2 py-1 text-gray-2"
                                                        onKeyDown={(e) => {
                                                            if (e.key === "Escape") handleEnterPressTransition("Escape");
                                                        }}
                                                    />
                                                </form>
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
                                            <div className={"flex flex-col gap-[8px]"}>
                                                {(word.examples && word.examples.length > 0)
                                                    ? (
                                                        word.examples.map((ex) => (
                                                            <div
                                                                key={ex.id}
                                                                className="flex justify-between items-start gap-2 py-0.5"
                                                            >
                                                                <p className="flex-1 min-w-0 text-white text-[14px] leading-[1.35] break-words">
                                                                    {ex.text}
                                                                </p>
                                                                <button
                                                                    onClick={() => setConfirmingExample(ex)}
                                                                    aria-label={translation["widget.PersonalDictionary.popup.example.delete.aria"]}
                                                                    className="flex-shrink-0 w-[22px] h-[22px] -mt-0.5 rounded-md text-[#606060] hover:text-[#C62828] hover:bg-[rgba(198,40,40,0.12)] transition-colors flex items-center justify-center cursor-pointer"
                                                                >
                                                                    <ExitIcon size={10}/>
                                                                </button>
                                                            </div>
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
                                    onClick={() => { setShowDeleteConfirm(false); setError(""); }}
                                >
                                    {translation["widget.PersonalDictionary.popup.delete.cancel"] || "Отмена"}
                                </button>
                                {error && (
                                    <div className={"text-[#FF6F61] text-[12px] py-[5px]"}>{error}</div>
                                )}
                            </div>
                        )}
                    </motion.div>
                </motion.div>
            )}
        </AnimatePresence>
        <ConfirmDeleteExampleModal
            example={confirmingExample}
            onClose={() => setConfirmingExample(null)}
            onConfirm={handlerDeleteExample}
        />
        </>
    );
};