import {useEffect, useRef, useState} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {ChevronDownIcon, ChevronUpIcon} from "@heroicons/react/16/solid";
import {GlobeIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";

const locales: Record<string, string> = {
    "ru": "Русский",
    "en": "English",
    "de": "Deutsch",
    "el": "Ελληνικά",
    "es": "Español",
    "it": "Italiano",
    "pt": "Português"
}

export const LanguageSelect = observer(() => {
    const [isOpen, setIsOpen] = useState(false);
    const ref = useRef<HTMLDivElement>(null);
    const { changeLang, editLang, currentLang } = useTranslate();

    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (ref.current && !ref.current.contains(event.target as Node)) {
                setIsOpen(false);
            }
        };

        document.addEventListener("mousedown", handleClickOutside);
        return () => document.removeEventListener("mousedown", handleClickOutside);
    }, []);

    const changeLanguage = async (lang: string) => {
        await changeLang(lang);
        await editLang(lang);
        setIsOpen(false);
    };

    if (!currentLang) return null;

    return (
        <article ref={ref} className="relative w-[110px] sm:w-[123px] text-white text-sm group">
            <button
                onClick={() => setIsOpen(prev => !prev)}
                className={cn(
                    "cursor-pointer flex items-center justify-between w-full border border-[#656565] py-2 px-2 sm:py-[8px] sm:px-[10px] bg-transparent transition-colors",
                    isOpen ? "rounded-t-[10px] border-b-0 pb-[9px]" : "rounded-[10px]"
                )}
                aria-label="Select language"
                aria-expanded={isOpen}
            >
                <div className="flex items-center gap-1 sm:gap-2">
                    <GlobeIcon className="w-4 h-4 sm:w-5 sm:h-5 text-[#D1D1D1]" />
                    <span className="text-[14px] sm:text-[16px] leading-[20px] truncate max-w-[70px] sm:max-w-none">
            {locales[currentLang]}
          </span>
                </div>
                {isOpen ? (
                    <ChevronUpIcon className="w-4 h-4 sm:w-5 sm:h-5 text-white" />
                ) : (
                    <ChevronDownIcon className="w-4 h-4 sm:w-5 sm:h-5 text-white" />
                )}
            </button>

            {isOpen && (
                <ul
                    className="absolute z-50 w-full rounded-b-[10px] border border-[#656565] border-t-0 bg-[#1D1A1A] max-h-60 overflow-y-auto shadow-lg"
                    role="menu"
                >
                    {Object.entries(locales)
                        .filter(([key]) => key !== currentLang)
                        .map(([key, label]) => (
                            <li
                                key={key}
                                onClick={() => changeLanguage(key)}
                                className="px-3 py-2 cursor-pointer hover:bg-[#292929] transition-colors text-[14px] sm:text-[16px]"
                                role="menuitem"
                            >
                                {label}
                            </li>
                        ))}
                </ul>
            )}
        </article>
    );
});