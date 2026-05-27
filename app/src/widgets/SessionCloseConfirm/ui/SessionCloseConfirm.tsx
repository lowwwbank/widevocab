import {type FC} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {cn} from "@heroui/react";
import {ExitIcon, WarningIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    isOpen: boolean;
    onCancel: () => void;
    onConfirm: () => void;
}

export const SessionCloseConfirm: FC<IProps> = ({isOpen, onCancel, onConfirm}) => {
    const {translation} = useTranslate();

    return (
        <AnimatePresence>
            {isOpen && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-50 bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                    onClick={onCancel}
                >
                    <motion.article
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                        transition={{duration: 0.2}}
                        onClick={(e) => e.stopPropagation()}
                        className={cn(
                            "relative w-full sm:w-[440px] bg-[#1D1A1A] rounded-[20px]",
                            "shadow-[-2px_4px_24px_4px_rgba(0,0,0,0.55)]",
                            "p-[30px_24px] sm:p-[40px]",
                            "flex flex-col gap-5 sm:gap-6"
                        )}
                    >
                        <button
                            type="button"
                            onClick={onCancel}
                            aria-label={translation["widget.sessionClose.cancel"]}
                            className="absolute top-[14px] right-4 sm:top-[18px] sm:right-5 text-[#D1D1D1] hover:text-white transition-colors duration-200 cursor-pointer"
                        >
                            <ExitIcon/>
                        </button>

                        <div
                            aria-hidden="true"
                            className={cn(
                                "self-start shrink-0",
                                "w-11 h-11 sm:w-14 sm:h-14",
                                "rounded-[12px] sm:rounded-[14px]",
                                "bg-[rgba(249,100,67,0.12)] border border-[rgba(249,100,67,0.3)]",
                                "text-[#F96443]",
                                "flex items-center justify-center"
                            )}
                        >
                            <WarningIcon className="w-5 h-5 sm:w-6 sm:h-6"/>
                        </div>

                        <header className="flex flex-col gap-2.5 pr-7">
                            <h2 className="text-white text-[18px] sm:text-[20px] leading-[1.3]">
                                {translation["widget.sessionClose.title"]}
                            </h2>
                            <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.5]">
                                {translation["widget.sessionClose.description"]}
                            </p>
                        </header>

                        <div className="flex gap-3 sm:gap-5">
                            <button
                                type="button"
                                onClick={onConfirm}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "bg-transparent rounded-[10px] border border-[#C62828] text-[#C62828]",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-colors duration-200 cursor-pointer",
                                    "hover:bg-[rgba(198,40,40,0.12)]"
                                )}
                            >
                                {translation["widget.sessionClose.confirm"]}
                            </button>
                            <button
                                type="button"
                                onClick={onCancel}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "bg-[#F96443] rounded-[10px] text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-opacity duration-200 hover:opacity-85 cursor-pointer"
                                )}
                            >
                                {translation["widget.sessionClose.cancel"]}
                            </button>
                        </div>
                    </motion.article>
                </motion.div>
            )}
        </AnimatePresence>
    );
};
