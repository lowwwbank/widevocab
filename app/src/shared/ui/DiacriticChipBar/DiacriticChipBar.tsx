import type {FC} from "react";
import {cn} from "@heroui/react";

interface IProps {
    studyLanguage: string;
    onPick: (char: string) => void;
    className?: string;
}

const DIACRITICS_BY_LANG: Record<string, string[]> = {
    de: ["ä", "ö", "ü", "ß", "é", "è", "à", "ç"],
    es: ["á", "é", "í", "ó", "ú", "ñ", "ü", "¿", "¡"],
    it: ["à", "è", "é", "ì", "ò", "ù", "ó", "î", "ú"],
    fr: ["é", "è", "ê", "ë", "à", "â", "ç", "î", "ï", "ô", "ù", "û", "œ", "ÿ", "æ"],
};

export const DiacriticChipBar: FC<IProps> = ({studyLanguage, onPick, className}) => {
    const chars = DIACRITICS_BY_LANG[studyLanguage];
    if (!chars) return null;

    return (
        <div
            className={cn(
                "flex flex-wrap justify-center gap-2 sm:gap-2.5",
                className,
            )}
            role="toolbar"
            aria-label="Special characters"
        >
            {chars.map((char) => (
                <button
                    key={char}
                    type="button"
                    onMouseDown={(e) => e.preventDefault()}
                    onClick={() => onPick(char)}
                    className="min-w-[40px] sm:min-w-[44px] h-[40px] sm:h-[44px] px-2.5 sm:px-3 bg-[#3E3D3D] border border-[#656565] rounded-[10px] text-white text-[18px] sm:text-[20px] inline-flex items-center justify-center shadow-lg transition-all duration-200 hover:scale-110 hover:shadow-xl hover:border-white/30 active:bg-[#515151]"
                >
                    {char}
                </button>
            ))}
        </div>
    );
};
