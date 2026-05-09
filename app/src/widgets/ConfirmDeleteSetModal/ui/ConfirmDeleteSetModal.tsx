import {type FC} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {ExitIcon} from "@/shared/icons";
import {Spinner} from "@/shared/ui";
import {useCatalogWordSet, useTranslate} from "@/shared/hooks";
import {tPlural} from "@/shared/utils/plural";
import {fillTemplate} from "@/shared/utils/template";
import type {ICatalogWordSetSummary} from "@/shared/api/catalogWordSets";

interface IProps {
    set: ICatalogWordSetSummary | null;
    onClose: () => void;
    onConfirm: () => Promise<void>;
}

export const ConfirmDeleteSetModal: FC<IProps> = observer(({set, onClose, onConfirm}) => {
    const {translation, currentLang} = useTranslate();
    const {deleting} = useCatalogWordSet();

    const hasUsers = (set?.usersCount ?? 0) > 0;
    const usersCount = set?.usersCount ?? 0;

    const handleConfirm = () => {
        if (deleting) return;
        void onConfirm();
    };

    return (
        <AnimatePresence>
            {set !== null && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-50 bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                    onClick={() => !deleting && onClose()}
                >
                    <motion.article
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                        transition={{duration: 0.2}}
                        onClick={(e) => e.stopPropagation()}
                        className={cn(
                            "w-full sm:w-[480px] bg-[#1D1A1A] rounded-[20px]",
                            "shadow-[-2px_4px_24px_4px_rgba(0,0,0,0.55)]",
                            "p-6 sm:p-[40px]",
                            "flex flex-col gap-5 sm:gap-6",
                            "relative"
                        )}
                    >
                        <button
                            type="button"
                            onClick={onClose}
                            disabled={deleting}
                            aria-label={translation["admin.wordSets.deleteConfirm.cancel"]}
                            className={cn(
                                "absolute top-4 right-5 sm:top-[18px] sm:right-5",
                                "text-[#D1D1D1] hover:text-white transition-colors duration-200",
                                "cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                            )}
                        >
                            <ExitIcon/>
                        </button>

                        <header className="flex flex-col gap-2.5 sm:gap-3 pr-6">
                            <h2 className="text-white text-[18px] sm:text-[20px] leading-[1.3]">
                                {fillTemplate(
                                    translation["admin.wordSets.deleteConfirm.title"],
                                    set?.name ?? ""
                                )}
                            </h2>
                            <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.5]">
                                {hasUsers
                                    ? tPlural(
                                        translation,
                                        currentLang,
                                        "admin.wordSets.deleteConfirm.descWithUsers",
                                        usersCount,
                                    )
                                    : translation["admin.wordSets.deleteConfirm.descNoUsers"]}
                            </p>
                        </header>

                        {hasUsers && (
                            <div className={cn(
                                "flex flex-col gap-2.5",
                                "px-3.5 sm:px-4 py-3 sm:py-3.5",
                                "rounded-[10px]",
                                "bg-[rgba(249,100,67,0.06)] border border-[rgba(249,100,67,0.25)]"
                            )}>
                                <div className="flex items-start gap-2.5 text-[12px] sm:text-[13px] text-[#E4E4E4] leading-[1.4]">
                                    <span className="text-[#F96443] flex-shrink-0 leading-none mt-0.5">●</span>
                                    <span>
                                        {tPlural(
                                            translation,
                                            currentLang,
                                            "admin.wordSets.deleteConfirm.infoBlock.users",
                                            usersCount,
                                        )}
                                    </span>
                                </div>
                                <div className="flex items-start gap-2.5 text-[12px] sm:text-[13px] text-[#A5A5A5] leading-[1.4]">
                                    <span className="text-[#F96443] flex-shrink-0 leading-none mt-0.5">●</span>
                                    <span>{translation["admin.wordSets.deleteConfirm.infoBlock.wordsKept"]}</span>
                                </div>
                                <div className="flex items-start gap-2.5 text-[12px] sm:text-[13px] text-[#A5A5A5] leading-[1.4]">
                                    <span className="text-[#F96443] flex-shrink-0 leading-none mt-0.5">●</span>
                                    <span>{translation["admin.wordSets.deleteConfirm.infoBlock.audioCleanup"]}</span>
                                </div>
                            </div>
                        )}

                        <div className="flex gap-3 sm:gap-5">
                            <button
                                type="button"
                                onClick={onClose}
                                disabled={deleting}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "bg-transparent rounded-[10px] border border-white text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-colors duration-200 cursor-pointer",
                                    "hover:border-[#C62828] hover:text-[#C62828]",
                                    "disabled:opacity-50 disabled:cursor-not-allowed"
                                )}
                            >
                                {translation["admin.wordSets.deleteConfirm.cancel"]}
                            </button>
                            <button
                                type="button"
                                onClick={handleConfirm}
                                disabled={deleting}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "inline-flex items-center justify-center gap-2",
                                    "bg-[#C62828] rounded-[10px] text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-opacity duration-200 cursor-pointer",
                                    "hover:opacity-85",
                                    "disabled:opacity-60 disabled:cursor-not-allowed"
                                )}
                            >
                                {deleting && <Spinner size={16}/>}
                                {deleting
                                    ? translation["admin.wordSets.deleteConfirm.deleting"]
                                    : translation["admin.wordSets.deleteConfirm.cta"]}
                            </button>
                        </div>
                    </motion.article>
                </motion.div>
            )}
        </AnimatePresence>
    );
});
