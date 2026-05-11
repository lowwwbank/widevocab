import {type FC} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {cn} from "@heroui/react";
import {DeleteIcon, ExitIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";
import type {IWordExample} from "@/entities/stores";

interface IProps {
    example: IWordExample | null;
    onClose: () => void;
    onConfirm: () => Promise<void>;
}

export const ConfirmDeleteExampleModal: FC<IProps> = ({example, onClose, onConfirm}) => {
    const {translation} = useTranslate();

    const handleConfirm = () => {
        void onConfirm();
    };

    return (
        <AnimatePresence>
            {example !== null && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-50 bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                    onClick={onClose}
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
                            "flex flex-col gap-5 sm:gap-6 relative"
                        )}
                    >
                        <button
                            type="button"
                            onClick={onClose}
                            aria-label={translation["widget.PersonalDictionary.popup.example.delete.cancel"]}
                            className="absolute top-4 right-5 sm:top-[18px] sm:right-5 text-[#D1D1D1] hover:text-white transition-colors duration-200 cursor-pointer"
                        >
                            <ExitIcon/>
                        </button>

                        <div
                            aria-hidden="true"
                            className={cn(
                                "self-start flex-shrink-0 inline-flex items-center justify-center",
                                "w-11 h-11 sm:w-14 sm:h-14 rounded-[12px] sm:rounded-[14px]",
                                "bg-[rgba(198,40,40,0.12)] border border-[rgba(198,40,40,0.3)]",
                                "text-[#C62828]"
                            )}
                        >
                            <DeleteIcon size={22}/>
                        </div>

                        <div className="flex flex-col gap-2.5 pr-6">
                            <h2 className="text-[18px] sm:text-[20px] text-white leading-[1.3]">
                                {translation["widget.PersonalDictionary.popup.example.delete.title"]}
                            </h2>
                            <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.5]">
                                {translation["widget.PersonalDictionary.popup.example.delete.description"]}
                            </p>
                        </div>

                        <blockquote className={cn(
                            "bg-[#292929] border-l-2 border-[#C62828] rounded-[10px]",
                            "p-3 sm:p-3.5",
                            "text-[13px] sm:text-[14px] text-[#E4E4E4] italic leading-[1.45] break-words m-0"
                        )}>
                            {example.text}
                        </blockquote>

                        <div className="flex gap-3 sm:gap-5">
                            <button
                                type="button"
                                onClick={onClose}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "bg-transparent rounded-[10px] border border-white text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-colors duration-200 cursor-pointer",
                                    "hover:border-[#C62828] hover:text-[#C62828]"
                                )}
                            >
                                {translation["widget.PersonalDictionary.popup.example.delete.cancel"]}
                            </button>
                            <button
                                type="button"
                                onClick={handleConfirm}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "bg-[#C62828] rounded-[10px] text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-opacity duration-200 hover:opacity-85 cursor-pointer"
                                )}
                            >
                                {translation["widget.PersonalDictionary.popup.example.delete.cta"]}
                            </button>
                        </div>
                    </motion.article>
                </motion.div>
            )}
        </AnimatePresence>
    );
};
