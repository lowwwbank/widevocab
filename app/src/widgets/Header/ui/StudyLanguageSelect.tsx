import {useEffect, useState} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {ChevronDownIcon} from "@heroicons/react/16/solid";
import {CloseIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";

interface StudyLanguageOption {
    code: string;
    name: string;
    wordsCount: number;
    available: boolean;
}

const STUB_OPTIONS: StudyLanguageOption[] = [
    {code: "EN", name: "English", wordsCount: 710, available: true},
    {code: "ES", name: "Español", wordsCount: 0, available: false},
    {code: "DE", name: "Deutsch", wordsCount: 0, available: false},
    {code: "FR", name: "Français", wordsCount: 0, available: false},
];

export const StudyLanguageSelect = () => {
    const {translation} = useTranslate();
    const [isOpen, setIsOpen] = useState(false);
    const [activeCode, setActiveCode] = useState("EN");

    useEffect(() => {
        document.body.style.overflow = isOpen ? "hidden" : "auto";
        return () => {
            document.body.style.overflow = "auto";
        };
    }, [isOpen]);

    const active = STUB_OPTIONS.find(o => o.code === activeCode) ?? STUB_OPTIONS[0];

    const handleSelect = (code: string) => {
        setActiveCode(code);
        setIsOpen(false);
    };

    return (
        <>
            <button
                type="button"
                onClick={() => setIsOpen(true)}
                aria-label={translation["header.studyLanguage.title"]}
                className="cursor-pointer flex items-center gap-1.5 sm:gap-2 h-8 sm:h-[38px] px-2 sm:px-3 bg-[#292929] border border-[#656565] rounded-[10px] transition-opacity hover:opacity-85"
            >
                <span className="flex items-center justify-center w-[26px] h-4 sm:w-7 sm:h-[18px] bg-[#3E3D3D] rounded-[5px] text-white text-[9px] sm:text-[10px] font-medium tracking-[0.3px]">
                    {active.code}
                </span>
                <span className="text-white text-[13px] sm:text-[14px] leading-[20px]">
                    {active.name}
                </span>
                <ChevronDownIcon className="w-3 h-3 sm:w-4 sm:h-4 text-[#D1D1D1]"/>
            </button>

            <AnimatePresence>
                {isOpen && (
                    <motion.div
                        initial={{opacity: 0}}
                        animate={{opacity: 1}}
                        exit={{opacity: 0}}
                        className="fixed inset-0 z-[60] bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                        onClick={() => setIsOpen(false)}
                    >
                        <motion.article
                            initial={{opacity: 0, scale: 0.95}}
                            animate={{opacity: 1, scale: 1}}
                            exit={{opacity: 0, scale: 0.95}}
                            transition={{duration: 0.2}}
                            onClick={(e) => e.stopPropagation()}
                            className="w-full max-w-[532px] bg-[#1D1A1A] rounded-[20px] overflow-hidden shadow-[-2px_4px_24px_4px_rgba(0,0,0,0.55)] flex flex-col"
                        >
                            <div className="relative h-[90px] sm:h-[120px] bg-[linear-gradient(135deg,#1f1f3d,#3b3b7a)] flex items-center justify-center">
                                <span className="text-white text-[48px] sm:text-[64px] leading-none select-none">
                                    🌐
                                </span>
                                <button
                                    type="button"
                                    onClick={() => setIsOpen(false)}
                                    aria-label="Close"
                                    className="absolute top-3 right-3 w-7 h-7 rounded-full bg-white/[0.12] flex items-center justify-center text-white cursor-pointer hover:bg-white/20 transition-colors"
                                >
                                    <CloseIcon/>
                                </button>
                            </div>

                            <div className="px-5 sm:px-6 pt-4 sm:pt-5 pb-3 sm:pb-4 border-b border-[#303030]">
                                <h2 className="text-white text-[18px] sm:text-[22px] leading-tight">
                                    {translation["header.studyLanguage.title"]}
                                </h2>
                                <p className="hidden sm:block mt-1.5 text-[14px] text-[#A5A5A5] leading-[1.4]">
                                    {translation["header.studyLanguage.description"]}
                                </p>
                            </div>

                            <ul className="px-5 sm:px-6 py-2 max-h-[260px] sm:max-h-[320px] overflow-y-auto">
                                {STUB_OPTIONS.map((opt) => {
                                    const isActive = opt.code === active.code;
                                    return (
                                        <li
                                            key={opt.code}
                                            onClick={() => opt.available && handleSelect(opt.code)}
                                            className={
                                                "flex items-center gap-3 py-2.5 border-b border-[#2a2a2a] last:border-b-0 " +
                                                (opt.available
                                                    ? "cursor-pointer hover:opacity-85"
                                                    : "opacity-50 cursor-not-allowed")
                                            }
                                        >
                                            <span className="flex items-center justify-center w-8 h-5 sm:w-9 sm:h-6 bg-[#3E3D3D] rounded-[5px] text-white text-[10px] sm:text-[11px] font-medium tracking-[0.3px]">
                                                {opt.code}
                                            </span>
                                            <div className="flex-1 min-w-0">
                                                <p className="text-white text-[14px] sm:text-[16px] leading-tight truncate">
                                                    {opt.name}
                                                </p>
                                                <p className="text-[#606060] text-[11px] sm:text-[12px] mt-0.5 truncate">
                                                    {opt.wordsCount} {translation["header.studyLanguage.wordsCount"]}
                                                </p>
                                            </div>
                                            {isActive && (
                                                <span className="text-[#43A047] text-[16px] sm:text-[18px] font-medium leading-none">
                                                    ✓
                                                </span>
                                            )}
                                        </li>
                                    );
                                })}
                            </ul>

                            <div className="px-5 sm:px-6 py-4 border-t border-[#303030]">
                                <button
                                    type="button"
                                    disabled
                                    className="w-full h-11 bg-[#3E3D3D] text-[#A5A5A5] text-[14px] rounded-[10px] cursor-not-allowed"
                                >
                                    + {translation["header.studyLanguage.addLanguage"]}
                                </button>
                            </div>
                        </motion.article>
                    </motion.div>
                )}
            </AnimatePresence>
        </>
    );
};
