import {type FC, useEffect, useState} from "react";
import {observer} from "mobx-react-lite";
import {AnimatePresence, motion} from "framer-motion";
import {cn} from "@heroui/react";
import {ExitIcon} from "@/shared/icons";
import {useProfile, useTranslate, useWordSets} from "@/shared/hooks";
import {tPlural} from "@/shared/utils/plural";
import {getCategoryEmoji, getCategoryGradient} from "@/shared/utils/categoryEmoji";
import type {Difficulty} from "@/shared/api/wordSets";
import {ConfirmDelete} from "./ConfirmDelete";

interface IProps {
    isOpen: boolean;
    setId: number | null;
    onClose: () => void;
}

const DIFFICULTY_BADGE: Record<Difficulty, string> = {
    BEGINNER: "bg-[#43A047] text-white",
    INTERMEDIATE: "bg-[#F96443] text-white",
    ADVANCED: "bg-[#C62828] text-white",
};

const capitalize = (value: string): string =>
    value ? value.charAt(0).toUpperCase() + value.slice(1).toLowerCase() : value;

export const WordSetDetails: FC<IProps> = observer(({isOpen, setId, onClose}) => {
    const {translation, currentLang} = useTranslate();
    const {profile} = useProfile();
    const {selectedSet, addResult, fetchDetails, addSet, removeSet, resetAddResult} = useWordSets();
    const [showConfirm, setShowConfirm] = useState(false);

    useEffect(() => {
        if (!isOpen || setId === null) return;
        resetAddResult();
        fetchDetails(setId);
    }, [isOpen, setId, fetchDetails, resetAddResult]);

    useEffect(() => {
        if (!isOpen) {
            setShowConfirm(false);
            return;
        }
        document.body.style.overflow = "hidden";
        return () => {
            document.body.style.overflow = "auto";
        };
    }, [isOpen]);

    const isReady = selectedSet !== null && setId !== null && selectedSet.id === setId;

    const studyLabel = profile?.studyLanguages?.[profile?.studyLanguage ?? ""] ?? "";
    const nativeLabel = profile?.nativeLanguages?.[profile?.nativeLanguage ?? ""] ?? "";

    const handleAdd = async () => {
        if (!isReady || !selectedSet) return;
        await addSet(selectedSet.id);
    };

    const handleConfirmDelete = async () => {
        if (!isReady || !selectedSet) return;
        setShowConfirm(false);
        await removeSet(selectedSet.id);
    };

    return (
        <>
            <AnimatePresence>
                {isOpen && (
                    <motion.div
                        initial={{opacity: 0}}
                        animate={{opacity: 1}}
                        exit={{opacity: 0}}
                        className="fixed inset-0 z-40 bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                        onClick={onClose}
                    >
                        <motion.article
                            initial={{opacity: 0, scale: 0.95}}
                            animate={{opacity: 1, scale: 1}}
                            exit={{opacity: 0, scale: 0.95}}
                            transition={{duration: 0.2}}
                            onClick={(e) => e.stopPropagation()}
                            className={cn(
                                "w-full sm:w-[680px] max-w-[680px] bg-[#1D1A1A] rounded-[20px]",
                                "shadow-[-2px_4px_24px_4px_rgba(0,0,0,0.55)]",
                                "flex flex-col overflow-hidden max-h-[82vh]"
                            )}
                        >
                            <div
                                className="relative h-[100px] sm:h-[120px] flex items-center justify-center shrink-0"
                                style={{background: isReady
                                    ? getCategoryGradient(selectedSet!.category)
                                    : "linear-gradient(135deg, #1f1f3d, #3b3b7a)"}}
                            >
                                <span className="text-[52px] sm:text-[64px] leading-none select-none">
                                    {isReady ? getCategoryEmoji(selectedSet!.category) : "📚"}
                                </span>
                                {isReady && selectedSet!.isAdded && (
                                    <div
                                        className={cn(
                                            "absolute top-3 sm:top-3.5 left-4",
                                            "flex items-center gap-1.5",
                                            "bg-[rgba(67,160,71,0.2)] border border-[#43A047]",
                                            "rounded-[20px] px-2.5 py-1",
                                            "text-[#43A047] text-[11px] sm:text-[12px]"
                                        )}
                                    >
                                        <span aria-hidden>✓</span>
                                        {translation["widget.wordSets.addedToDictBadge"]}
                                    </div>
                                )}
                                <button
                                    type="button"
                                    onClick={onClose}
                                    aria-label="Close"
                                    className="absolute top-3 right-4 sm:top-4 sm:right-5 text-[#D1D1D1] hover:text-white transition-colors duration-200 p-1 cursor-pointer"
                                >
                                    <ExitIcon/>
                                </button>
                            </div>

                            {isReady ? (
                                <>
                                    <div className="px-5 sm:px-6 pt-4 sm:pt-5 pb-3.5 sm:pb-4 border-b border-[#303030] shrink-0">
                                        <h2 className="text-white text-[20px] sm:text-[22px] leading-tight mb-1.5">
                                            {selectedSet!.name}
                                        </h2>
                                        <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.4] mb-2.5 sm:mb-3">
                                            {selectedSet!.fullDescription ?? selectedSet!.shortDescription}
                                        </p>
                                        <div className="flex items-center gap-1.5 sm:gap-2 flex-wrap">
                                            <span
                                                className={cn(
                                                    "font-medium uppercase tracking-[0.4px]",
                                                    "text-[11px] rounded-[6px] py-1 px-2.5",
                                                    DIFFICULTY_BADGE[selectedSet!.difficulty]
                                                )}
                                            >
                                                {capitalize(selectedSet!.difficulty)}
                                            </span>
                                            <span
                                                className={cn(
                                                    "font-medium uppercase tracking-[0.4px]",
                                                    "text-[11px] rounded-[6px] py-1 px-2.5",
                                                    "bg-[#3E3D3D] text-[#A5A5A5]"
                                                )}
                                            >
                                                {capitalize(selectedSet!.category)}
                                            </span>
                                            <span
                                                className="ml-auto text-[12px] text-[#606060] tracking-[-0.13px] whitespace-nowrap"
                                            >
                                                {selectedSet!.wordCount} {translation["widget.wordSets.words"]}
                                            </span>
                                        </div>
                                    </div>

                                    <div
                                        className={cn(
                                            "scrollbar px-5 sm:px-6 py-3.5 sm:py-4",
                                            "max-h-[220px] sm:max-h-[320px] sm:h-[320px] overflow-y-auto"
                                        )}
                                    >
                                        <div className="grid grid-cols-2 pb-2 mb-0.5 border-b border-[#303030]">
                                            <span className="text-[11px] text-[#606060] uppercase tracking-[0.5px]">
                                                {studyLabel}
                                            </span>
                                            <span className="text-[11px] text-[#606060] uppercase tracking-[0.5px]">
                                                {nativeLabel}
                                            </span>
                                        </div>
                                        <div className="grid grid-cols-2">
                                            {selectedSet!.words.map((item, index) => (
                                                <div
                                                    key={`${item.studyLangWord}-${index}`}
                                                    className="contents"
                                                >
                                                    <div
                                                        className="text-white text-[14px] py-2 sm:py-2.5 pr-3 sm:pr-6 border-b border-[#2a2a2a]"
                                                    >
                                                        {item.studyLangWord}
                                                    </div>
                                                    <div
                                                        className="text-[#A5A5A5] text-[14px] py-2 sm:py-2.5 border-b border-[#2a2a2a]"
                                                    >
                                                        {item.userLangWord}
                                                        {item.isInDictionary && !selectedSet!.isAdded && (
                                                            <span
                                                                className={cn(
                                                                    "inline-flex items-center align-middle ml-1.5 sm:ml-2",
                                                                    "bg-[rgba(67,160,71,0.15)] text-[#43A047]",
                                                                    "text-[9px] sm:text-[10px] font-medium tracking-[0.3px]",
                                                                    "uppercase rounded-[4px] px-1.5 sm:px-2 py-0.5",
                                                                    "whitespace-nowrap"
                                                                )}
                                                            >
                                                                {translation["widget.wordSets.alreadyInDict"]}
                                                            </span>
                                                        )}
                                                    </div>
                                                </div>
                                            ))}
                                        </div>
                                    </div>

                                    <div className="px-5 sm:px-6 pt-3.5 pb-4 sm:py-4 border-t border-[#303030] shrink-0 bg-[#1D1A1A]">
                                        {selectedSet!.isAdded ? (
                                            <>
                                                {addResult && (
                                                    <p
                                                        className="text-[12px] text-[#606060] text-center mb-3 tracking-[-0.13px]"
                                                    >
                                                        {tPlural(
                                                            translation,
                                                            currentLang,
                                                            "widget.wordSets.addedInfo.added",
                                                            addResult.addedCount,
                                                        )}
                                                        {" · "}
                                                        {tPlural(
                                                            translation,
                                                            currentLang,
                                                            "widget.wordSets.addedInfo.skipped",
                                                            addResult.skippedDuplicates,
                                                        )}
                                                    </p>
                                                )}
                                                <div className="flex gap-3">
                                                    <button
                                                        type="button"
                                                        className={cn(
                                                            "flex-1 h-[44px] sm:h-[46px] rounded-[10px]",
                                                            "bg-[#3E3D3D] text-[#A5A5A5]",
                                                            "text-[14px] sm:text-[16px]",
                                                            "flex items-center justify-center gap-2 cursor-default"
                                                        )}
                                                    >
                                                        <span aria-hidden>✓</span>
                                                        {translation["widget.wordSets.added"]}
                                                    </button>
                                                    <button
                                                        type="button"
                                                        onClick={() => setShowConfirm(true)}
                                                        className={cn(
                                                            "flex-1 h-[44px] sm:h-[46px] rounded-[10px]",
                                                            "bg-transparent border border-[#C62828] text-[#C62828]",
                                                            "text-[14px] sm:text-[16px]",
                                                            "transition-colors duration-200 cursor-pointer",
                                                            "hover:bg-[rgba(198,40,40,0.12)]"
                                                        )}
                                                    >
                                                        {translation["widget.wordSets.removeSet"]}
                                                    </button>
                                                </div>
                                            </>
                                        ) : (
                                            <button
                                                type="button"
                                                onClick={handleAdd}
                                                className={cn(
                                                    "w-full h-[44px] sm:h-[46px] rounded-[10px]",
                                                    "bg-[#F96443] text-white",
                                                    "text-[15px] sm:text-[16px]",
                                                    "transition-opacity duration-200 hover:opacity-85 cursor-pointer"
                                                )}
                                            >
                                                {translation["widget.wordSets.addToDict"]}
                                            </button>
                                        )}
                                    </div>
                                </>
                            ) : (
                                <div className="flex-1 min-h-[280px] sm:min-h-[420px] flex items-center justify-center">
                                    <span className="text-[#606060] text-[14px]">...</span>
                                </div>
                            )}
                        </motion.article>
                    </motion.div>
                )}
            </AnimatePresence>

            <ConfirmDelete
                isOpen={isOpen && showConfirm && isReady}
                setName={selectedSet?.name ?? ""}
                onCancel={() => setShowConfirm(false)}
                onConfirm={handleConfirmDelete}
            />
        </>
    );
});
