import {type FC} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {cn} from "@heroui/react";
import {ExitIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    isOpen: boolean;
    onLeave: () => void;
    onStay: () => void;
}

export const UnsavedChangesModal: FC<IProps> = ({isOpen, onLeave, onStay}) => {
    const {translation} = useTranslate();

    return (
        <AnimatePresence>
            {isOpen && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-50 bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                    onClick={onStay}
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
                            onClick={onStay}
                            aria-label="Close"
                            className="absolute top-4 right-5 sm:top-[18px] sm:right-5 text-[#D1D1D1] hover:text-white transition-colors duration-200 cursor-pointer"
                        >
                            <ExitIcon/>
                        </button>

                        <div className={cn(
                            "self-start flex-shrink-0 inline-flex items-center justify-center",
                            "w-11 h-11 sm:w-14 sm:h-14 rounded-[12px] sm:rounded-[14px]",
                            "bg-[rgba(249,100,67,0.12)] border border-[rgba(249,100,67,0.3)]",
                            "text-[#F96443]"
                        )}>
                            <svg
                                className="w-[18px] h-[18px] sm:w-[22px] sm:h-[22px]"
                                viewBox="0 0 15 15"
                                fill="none"
                            >
                                <path
                                    d="M9.44152 3.08386L12.1363 5.77865M13.6009 4.3046C13.9571 3.9485 14.1572 3.46548 14.1573 2.96182C14.1573 2.45815 13.9573 1.97509 13.6012 1.6189C13.2451 1.2627 12.7621 1.06256 12.2585 1.0625C11.7548 1.06244 11.2717 1.26246 10.9156 1.61856L1.92449 10.6118C1.76807 10.7677 1.65239 10.9598 1.58764 11.1709L0.697697 14.1029C0.680286 14.1611 0.678971 14.223 0.693891 14.282C0.708812 14.3409 0.739412 14.3948 0.782445 14.4377C0.825478 14.4807 0.879338 14.5112 0.938311 14.526C0.997285 14.5408 1.05917 14.5394 1.11741 14.5219L4.04998 13.6326C4.26096 13.5685 4.45296 13.4535 4.60914 13.2978L13.6009 4.3046Z"
                                    stroke="currentColor"
                                    strokeWidth="1.2"
                                    strokeLinecap="round"
                                    strokeLinejoin="round"
                                />
                            </svg>
                        </div>

                        <div className="flex flex-col gap-2.5 pr-6">
                            <h2 className="text-[18px] sm:text-[20px] text-white leading-[1.3]">
                                {translation["admin.wordSetForm.unsavedChanges.title"]}
                            </h2>
                            <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.5]">
                                {translation["admin.wordSetForm.unsavedChanges.desc"]}
                            </p>
                        </div>

                        <div className="flex gap-3 sm:gap-5">
                            <button
                                type="button"
                                onClick={onLeave}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "bg-transparent rounded-[10px] border border-[#C62828] text-[#C62828]",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-colors duration-200 cursor-pointer",
                                    "hover:bg-[rgba(198,40,40,0.12)]"
                                )}
                            >
                                {translation["admin.wordSetForm.unsavedChanges.leave"]}
                            </button>
                            <button
                                type="button"
                                onClick={onStay}
                                className={cn(
                                    "flex-1 h-[44px] sm:h-[39px]",
                                    "bg-[#F96443] rounded-[10px] text-white",
                                    "text-[14px] sm:text-[16px]",
                                    "transition-opacity duration-200 hover:opacity-90 cursor-pointer"
                                )}
                            >
                                {translation["admin.wordSetForm.unsavedChanges.stay"]}
                            </button>
                        </div>
                    </motion.article>
                </motion.div>
            )}
        </AnimatePresence>
    );
};
