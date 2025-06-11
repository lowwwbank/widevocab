import { type FC, useEffect, useState } from "react";
import { AnimatePresence, motion } from "framer-motion";
import { DeleteIcon, ExitIcon, ListenIcon, PenIcon, RefreshIcon, CheckIcon, CircleDotIcon } from "@/shared/icons";
import type {IIWordItem} from "@/entities/stores";
import {apiService} from "@/shared/api";
import {decodeBase64Audio, handlePlaySound} from "@/shared/utils/sound.ts";
import {useDictionary} from "@/shared/hooks";

type ModalProps = {
    isOpen: boolean;
    onClose: () => void;
    word: IWordItem | null;
};

export const WordCard: FC<ModalProps> = ({ isOpen, onClose, word }) => {
    const [isEditingTranslation, setIsEditingTranslation] = useState(false);
    const [isEditingExample, setIsEditingExample] = useState(false);
    const [exampleText, setExampleText] = useState("");
    const [translationText, setTranslationText] = useState("");
    const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
    const {deleteWord, updateDictionaryWords} = useDictionary();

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
        document.body.style.overflow = isOpen ? "hidden" : "auto";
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
                return <CheckIcon size={16}/>;
            case "learning":
                return <RefreshIcon size={16}/>;
            case "new":
                return <CircleDotIcon size={16}/>;
        }
    };

    const handlePlayAudioSound = async () => {
       try {
           const response = await apiService.dictionary.getWordAudio(word.langTo);
           decodeBase64Audio(response.base64Audio, `audio/${response.format}`)
               .then(audioBuffer => {
                   const audioContext = new AudioContext();
                   const source = audioContext.createBufferSource();
                   source.buffer = audioBuffer;
                   source.connect(audioContext.destination);
                   source.start();
               })
               .catch(console.error);
       } catch (e: unknown) {
           handlePlaySound(word.langTo, "en");
       }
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
                                                onClick={()=>handlePlayAudioSound()}
                                            >
                                                <ListenIcon size={12}/>
                                            </div>
                                        </div>
                                        <p className="text-[14px] font-bold leading-[0.9em] text-gray-2">{word.examples.join(", ")}</p>

                                        {isEditingTranslation
                                            ? (
                                                <input
                                                    type="text"
                                                    value={translationText}
                                                    onChange={(e) => setTranslationText(e.target.value)}
                                                    className="mt-2 w-full bg-transparent rounded px-2 py-1 text-gray-2"
                                                />
                                            )
                                            : (
                                                <div className="flex items-center gap-[5px]">
                                                    <div className="text-gray-2 text-[14px] font-bold">
                                                        {translationText}
                                                    </div>
                                                    <PenIcon
                                                        size={14}
                                                        className="cursor-pointer"
                                                        onClick={() => setIsEditingTranslation(true)}
                                                    />
                                                </div>
                                            )}

                                        <div
                                            className="w-full text-[14px] tracking-[-1.1%] rounded-[5px] px-[10px] py-[5px] font-bold flex items-center justify-center gap-[5px] bg-[#3F3F3F]">
                                            {getStatusText(word.status)}
                                            {getStatusIcon(word.status)}
                                        </div>

                                        <div className="">
                                            <p className="text-white font-normal text-[16px] mb-1">
                                                Примеры использования
                                            </p>
                                            {word.examples && word.examples.length > 0 ? (
                                                word.examples.map((ex, i) => (
                                                    <p key={i} className="text-[#606060] text-[12px] mb-1">
                                                        {ex}
                                                    </p>
                                                ))
                                            ) : !isEditingExample && (
                                                <p className="text-[#606060] text-[12px]">Нет примеров использования</p>
                                            )}

                                            {isEditingExample && (
                                                <input
                                                    value={exampleText}
                                                    onChange={(e) => setExampleText(e.target.value)}
                                                    className="w-full bg-gray-800 rounded px-2 py-1 text-white mt-2"
                                                    placeholder="Введите фразу/предложение"
                                                />
                                            )}

                                            {!isEditingExample && (
                                                <button
                                                    onClick={() => setIsEditingExample(true)}
                                                    className="text-white mt-[10px] text-[14px] font-normal"
                                                >
                                                    Добавить примеры +
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                </div>

                                {(isEditingTranslation || isEditingExample) && (
                                    <button
                                        onClick={() => {
                                            setIsEditingTranslation(false);
                                            setIsEditingExample(false);
                                        }}
                                        className="mt-[15px] h-[30px] w-full bg-[#F96443] hover:bg-[#FF7F50] text-[16px] flex items-center justify-center text-white px-[30px] py-[10px] rounded-[10px]"
                                    >
                                        Сохранить
                                    </button>
                                )}
                            </>
                        ) : (
                            <div className="text-center p-[20px]">
                                <div onClick={onClose}
                                     className="cursor-pointer text-[#D1D1D1] hover:text-white mb-[20px]">
                                    <ExitIcon size={12}/>
                                </div>
                                <p className="text-[16px] mb-[10px]">
                                    Вы уверены, что хотите удалить слово {word.langTo}?
                                </p>
                                <div
                                    onClick={()=>handlerDelete()}
                                    className="cursor-pointer bg-[#F96443] hover:bg-[#FF7F50] text-[16px] text-white w-full px-[30px] py-[10px] rounded-[10px] mb-2"
                                >
                                    Удалить
                                </div>
                                <button
                                    className="cursor-pointer bg-transparent border border-[#D1D1D1] w-full px-[30px] py-[10px] rounded-[10px] hover:text-[#FF7F50] hover:border-[#FF7F50]"
                                    onClick={() => setShowDeleteConfirm(false)}
                                >
                                    Отмена
                                </button>
                            </div>
                        )}
                    </motion.div>
                </motion.div>
            )}
        </AnimatePresence>
    );
};
