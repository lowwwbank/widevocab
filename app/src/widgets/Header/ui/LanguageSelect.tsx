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
    const {changeLang, editLang, currentLang} = useTranslate();

    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (ref.current && !ref.current.contains(event.target as Node)) {
                setIsOpen(false);
            }
        }
        document.addEventListener("mousedown", handleClickOutside);
        return () => document.removeEventListener("mousedown", handleClickOutside);
    }, []);

    const changeLanguage = async (lang: string) => {
        await changeLang(lang);
        await editLang(lang);
        
        setIsOpen(false);
    }

    return currentLang && (
        <article ref={ref} className="relative w-[123px] text-white text-sm group">
            <button
                onClick={() => setIsOpen(prev => !prev)}
                className={cn("cursor-pointer flex items-center justify-between w-full border border-[#656565] py-[8px] px-[10px] bg-transparent transition-colors", isOpen ? "rounded-t-[10px] border-b-0 pb-[9px]" : "rounded-[10px]")}
            >
                <div className="flex items-center gap-2">
                    <GlobeIcon className="w-5 h-5 text-[#D1D1D1]"/>
                    <span className={"text-[16px] leading-[20px]"}>{locales[currentLang]}</span>
                </div>
                {isOpen ? (
                    <ChevronUpIcon className="w-5 h-5 text-white"/>
                ) : (
                    <ChevronDownIcon className="w-5 h-5 text-white"/>
                )}
            </button>

            {isOpen && (
                <ul className="absolute z-10 w-full rounded-b-[10px] border border-[#656565] border-t-0 bg-[#1D1A1A] max-h-60 overflow-auto">
                    {Object.entries(locales)
                        .filter(([key]) => key !== currentLang)
                        .map(([key, label]) => (
                            <li
                                key={key}
                                onClick={() => changeLanguage(key as keyof typeof locales)}
                                className="px-3 py-2 cursor-pointer hover:bg-gray-700 transition-colors"
                            >
                                {label}
                            </li>
                        ))}
                </ul>
            )}
        </article>
    );
});