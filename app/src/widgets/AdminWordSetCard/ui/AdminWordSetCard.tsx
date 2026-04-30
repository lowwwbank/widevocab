import {type FC} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";
import {getCategoryEmoji, getCategoryGradient} from "@/shared/utils/categoryEmoji";
import type {Difficulty, ICatalogWordSetSummary} from "@/shared/api/catalogWordSets";

const fillTemplate = (template: string | undefined, value: string): string =>
    (template ?? "").replace(/\{0\}/g, value);

const formatDate = (iso: string): string => {
    const d = new Date(iso);
    if (isNaN(d.getTime())) return iso;
    return new Intl.DateTimeFormat(undefined, {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
    }).format(d);
};

const DIFFICULTY_BADGE: Record<Difficulty, string> = {
    BEGINNER: "bg-[#43A047] text-white",
    INTERMEDIATE: "bg-[#F96443] text-white",
    ADVANCED: "bg-[#C62828] text-white",
};

interface IProps {
    set: ICatalogWordSetSummary;
    onEdit: (id: number) => void;
    onDelete: (set: ICatalogWordSetSummary) => void;
}

export const AdminWordSetCard: FC<IProps> = observer(({set, onEdit, onDelete}) => {
    const {translation} = useTranslate();
    const categoryKey = set.category.toLowerCase();
    const difficultyKey = set.difficulty.toLowerCase();
    const pairLabel = `${set.studyLanguage.toUpperCase()} → ${set.nativeLanguage.toUpperCase()}`;

    const coverStyle = set.imageUrl
        ? undefined
        : {background: getCategoryGradient(categoryKey)};

    return (
        <div className={cn(
            "bg-[#292929] rounded-[16px] sm:rounded-[20px]",
            "p-[14px] sm:p-[20px]",
            "flex flex-col gap-[10px] sm:gap-[14px]",
        )}>
            <div
                className="w-full h-[72px] sm:h-[100px] rounded-[10px] sm:rounded-[12px] flex items-center justify-center text-[32px] sm:text-[44px] overflow-hidden"
                style={coverStyle}
            >
                {set.imageUrl
                    ? <img src={set.imageUrl} alt="" className="w-full h-full object-cover"/>
                    : <span>{getCategoryEmoji(categoryKey)}</span>
                }
            </div>

            <div className="flex flex-col gap-[2px] sm:gap-[4px]">
                <div className="text-white leading-[1.2] text-[14px] sm:text-[18px]">
                    {set.name}
                </div>
                <div className="text-[#606060] tracking-[-0.13px] text-[11px] sm:text-[12px]">
                    {fillTemplate(translation["admin.wordSets.card.wordsCount"], String(set.wordCount))}
                </div>
            </div>

            <div
                className="text-[#A5A5A5] text-[11px] sm:text-[12px] leading-[1.4] sm:leading-[1.5] overflow-hidden h-[2.8em] sm:h-[3em]"
                style={{
                    display: "-webkit-box",
                    WebkitLineClamp: 2,
                    WebkitBoxOrient: "vertical",
                }}
            >
                {set.shortDescription ?? ""}
            </div>

            <div className="flex flex-wrap gap-[5px] sm:gap-[6px]">
                <span className={cn(
                    "font-medium uppercase tracking-[0.3px] sm:tracking-[0.4px]",
                    "rounded-[5px] sm:rounded-[6px] py-[3px] sm:py-[4px] px-[7px] sm:px-[10px]",
                    "text-[9px] sm:text-[11px]",
                    DIFFICULTY_BADGE[set.difficulty],
                )}>
                    {translation[`catalog.difficulty.${difficultyKey}`]}
                </span>
                <span className={cn(
                    "font-medium uppercase tracking-[0.3px] sm:tracking-[0.4px]",
                    "rounded-[5px] sm:rounded-[6px] py-[3px] sm:py-[4px] px-[7px] sm:px-[10px]",
                    "text-[9px] sm:text-[11px]",
                    "bg-[#3E3D3D] text-[#A5A5A5]",
                )}>
                    {translation[`catalog.category.${categoryKey}`]}
                </span>
                <span className={cn(
                    "font-medium uppercase tracking-[0.5px]",
                    "rounded-[5px] sm:rounded-[6px] py-[3px] sm:py-[4px] px-[7px] sm:px-[10px]",
                    "text-[9px] sm:text-[11px]",
                    "bg-[#3E3D3D] text-[#E4E4E4]",
                )}>
                    {pairLabel}
                </span>
            </div>

            <div className="flex flex-wrap items-center gap-[6px] text-[10px] sm:text-[11px] text-[#606060] tracking-[-0.13px]">
                <span className="inline-flex items-center gap-[4px] sm:gap-[5px]">
                    <svg width="12" height="12" viewBox="0 0 16 16" fill="none">
                        <path d="M8 8a3 3 0 1 0 0-6 3 3 0 0 0 0 6ZM2 14a6 6 0 0 1 12 0H2Z" fill="#606060"/>
                    </svg>
                    {fillTemplate(translation["admin.wordSets.card.usersCount"], String(set.usersCount))}
                </span>
                <span className="w-[3px] h-[3px] rounded-full bg-[#606060] flex-shrink-0"/>
                <span>
                    {fillTemplate(translation["admin.wordSets.card.createdOn"], formatDate(set.createdAt))}
                </span>
            </div>

            <div className="flex gap-[6px] sm:gap-[8px] mt-auto pt-[4px] sm:pt-[6px]">
                <button
                    type="button"
                    onClick={() => onEdit(set.id)}
                    className={cn(
                        "flex-1 bg-transparent text-white border border-[#D1D1D1] rounded-[8px] sm:rounded-[10px]",
                        "py-[7px] sm:py-[9px] text-[12px] sm:text-[14px]",
                        "hover:bg-[rgba(255,255,255,0.06)] hover:border-white transition-colors duration-200",
                        "inline-flex items-center justify-center gap-[6px] cursor-pointer",
                    )}
                >
                    {translation["admin.wordSets.card.edit"]}
                </button>
                <button
                    type="button"
                    onClick={() => onDelete(set)}
                    aria-label={translation["admin.wordSets.card.deleteAria"]}
                    className={cn(
                        "w-[32px] h-[32px] sm:w-[40px] sm:h-[40px]",
                        "bg-transparent text-[#C62828] border border-[#515151] rounded-[8px] sm:rounded-[10px]",
                        "hover:bg-[rgba(198,40,40,0.12)] hover:border-[#C62828] transition-colors duration-200",
                        "inline-flex items-center justify-center flex-shrink-0 cursor-pointer",
                    )}
                >
                    <svg width="14" height="15" viewBox="0 0 14 15" fill="none">
                        <path d="M1 3.66667H13M11.6667 3.66667V13C11.6667 13.6667 11 14.3333 10.3333 14.3333H3.66667C3 14.3333 2.33333 13.6667 2.33333 13V3.66667M4.33333 3.66667V2.33333C4.33333 1.66667 5 1 5.66667 1H8.33333C9 1 9.66667 1.66667 9.66667 2.33333V3.66667M5.66667 7V11M8.33333 7V11" stroke="currentColor" strokeLinecap="round" strokeLinejoin="round"/>
                    </svg>
                </button>
            </div>
        </div>
    );
});
