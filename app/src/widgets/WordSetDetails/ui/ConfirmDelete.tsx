import {type FC, useEffect} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {cn} from "@heroui/react";
import {ExitIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    isOpen: boolean;
    setName: string;
    onCancel: () => void;
    onConfirm: () => void;
}

const fillTemplate = (template: string | undefined, value: string): string =>
    (template ?? "").replace(/\{0\}/g, value);

export const ConfirmDelete: FC<IProps> = ({isOpen, setName, onCancel, onConfirm}) => {
    const {translation} = useTranslate();

    useEffect(() => {
        if (!isOpen) return;
        document.body.style.overflow = "hidden";
        return () => {
            document.body.style.overflow = "auto";
        };
    }, [isOpen]);

    return (
        <AnimatePresence>
            {isOpen && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-[60] bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                    onClick={onCancel}
                >
                    <motion.article
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                        transition={{duration: 0.2}}
                        onClick={(e) => e.stopPropagation()}
                        className={cn(
                            "w-full sm:w-[440px] bg-[#1D1A1A] rounded-[20px]",
                            "shadow-[-2px_4px_24px_4px_rgba(0,0,0,0.55)]",
                            "p-6 sm:p-[40px]",
                            "flex flex-col gap-6 sm:gap-[30px]"
                        )}
                    >
                        <header className="flex justify-between items-start gap-4 sm:gap-5">
                            <div>
                                <h2 className="text-white text-[18px] sm:text-[20px] leading-tight mb-2 sm:mb-2.5">
                                    {translation["widget.wordSets.confirmDelete.title"]}
                                </h2>
                                <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.5]">
                                    {fillTemplate(
                                        translation["widget.wordSets.confirmDelete.description"],
                                        setName,
                                    )}
                                </p>
                            </div>
                            <button
                                type="button"
                                onClick={onCancel}
                                aria-label="Close"
                                className="shrink-0 text-[#D1D1D1] hover:text-white transition-colors duration-200 p-1 -m-1 cursor-pointer"
                            >
                                <ExitIcon/>
                            </button>
                        </header>

                        <div className="flex gap-3 sm:gap-5">
                            <button
                                type="button"
                                onClick={onCancel}
                                className={cn(
                                    "flex-1 sm:w-[170px] sm:flex-none h-[44px] sm:h-[39px]",
                                    "bg-transparent rounded-[10px] border border-white text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-colors duration-200 cursor-pointer",
                                    "hover:border-[#C62828] hover:text-[#C62828]"
                                )}
                            >
                                {translation["widget.wordSets.confirmDelete.cancel"]}
                            </button>
                            <button
                                type="button"
                                onClick={onConfirm}
                                className={cn(
                                    "flex-1 sm:w-[170px] sm:flex-none h-[44px] sm:h-[39px]",
                                    "bg-[#C62828] rounded-[10px] text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-opacity duration-200 hover:opacity-85 cursor-pointer"
                                )}
                            >
                                {translation["widget.wordSets.confirmDelete.delete"]}
                            </button>
                        </div>
                    </motion.article>
                </motion.div>
            )}
        </AnimatePresence>
    );
};
