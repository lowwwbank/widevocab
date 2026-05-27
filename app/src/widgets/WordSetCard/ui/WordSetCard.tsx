import {type FC, type MouseEvent, useState} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {useTranslate, useWordSets} from "@/shared/hooks";
import {Spinner} from "@/shared/ui";
import {getCategoryEmoji, getCategoryGradient} from "@/shared/utils/categoryEmoji";
import type {Difficulty, IWordSetSummary} from "@/shared/api/wordSets";

export type WordSetCardVariant = "catalog" | "dashboard";

interface IProps {
    set: IWordSetSummary;
    variant: WordSetCardVariant;
    onOpen?: () => void;
    onRemove?: () => void;
}

const DIFFICULTY_BADGE: Record<Difficulty, string> = {
    BEGINNER: "bg-[#43A047] text-white",
    INTERMEDIATE: "bg-[#F96443] text-white",
    ADVANCED: "bg-[#C62828] text-white",
};

const VARIANT_STYLES = {
    catalog: {
        card: "rounded-[16px] sm:rounded-[20px] p-[14px] sm:p-[20px] gap-[10px] sm:gap-[14px]",
        cover: "h-[72px] sm:h-[100px] rounded-[10px] sm:rounded-[12px] text-[32px] sm:text-[44px]",
        name: "text-[14px] sm:text-[18px]",
        wordCount: "text-[11px] sm:text-[12px]",
        description: "text-[11px] sm:text-[12px] leading-[1.4] sm:leading-[1.5] h-[2.8em] sm:h-[3em]",
        badgeGap: "gap-[6px] sm:gap-[8px]",
        badge: "text-[10px] sm:text-[11px] tracking-[0.3px] sm:tracking-[0.4px] rounded-[5px] sm:rounded-[6px] py-[3px] sm:py-[4px] px-[8px] sm:px-[10px]",
        button: "py-[8px] sm:py-[10px] rounded-[8px] sm:rounded-[10px] text-[12px] sm:text-[14px]",
    },
    dashboard: {
        card: "w-[140px] sm:w-[210px] flex-shrink-0 rounded-[16px] sm:rounded-[20px] p-[12px] sm:p-[18px] gap-[8px] sm:gap-[12px] hover:border-[#656565] active:border-[#656565]",
        cover: "h-[64px] sm:h-[100px] rounded-[8px] sm:rounded-[12px] text-[28px] sm:text-[40px]",
        name: "text-[13px] sm:text-[16px]",
        wordCount: "text-[11px] sm:text-[12px]",
        description: "text-[10px] sm:text-[12px] leading-[1.4] h-[2.8em]",
        badgeGap: "gap-[4px] sm:gap-[6px]",
        badge: "text-[9px] sm:text-[10px] tracking-[0.3px] rounded-[5px] py-[3px] px-[7px] sm:px-[8px]",
        button: "py-[7px] sm:py-[8px] rounded-[8px] text-[11px] sm:text-[12px]",
    },
} as const;

const capitalize = (value: string): string =>
    value ? value.charAt(0).toUpperCase() + value.slice(1).toLowerCase() : value;

export const WordSetCard: FC<IProps> = observer(({set, variant, onOpen, onRemove}) => {
    const {translation} = useTranslate();
    const {addSet} = useWordSets();
    const [isHovered, setIsHovered] = useState(false);
    const [isAdding, setIsAdding] = useState(false);

    const styles = VARIANT_STYLES[variant];
    const isAdded = set.isAdded;
    const isCatalog = variant === "catalog";
    const showRemoveState = isCatalog && isAdded && isHovered;

    const handleCardClick = () => {
        onOpen?.();
    };

    const handleButtonClick = async (event: MouseEvent<HTMLButtonElement>) => {
        event.stopPropagation();
        if (!isAdded) {
            if (isAdding) return;
            setIsAdding(true);
            try {
                await addSet(set.id);
            } finally {
                setIsAdding(false);
            }
            return;
        }
        if (showRemoveState) {
            onRemove?.();
        }
    };

    const coverStyle = set.imageUrl
        ? undefined
        : {background: getCategoryGradient(set.category)};

    let buttonClasses: string;
    if (!isAdded) {
        buttonClasses = isCatalog
            ? "bg-[#F96443] text-white hover:opacity-85"
            : "bg-[#3E3D3D] text-[#E4E4E4] hover:bg-[#F96443] hover:text-white";
    } else if (showRemoveState) {
        buttonClasses = "bg-[rgba(198,40,40,0.12)] text-[#C62828] border-[#C62828]";
    } else {
        buttonClasses = "bg-[#3E3D3D] text-[#A5A5A5] cursor-default";
    }

    const buttonText = !isAdded
        ? translation["widget.wordSets.addToDict"]
        : showRemoveState
            ? translation["widget.wordSets.removeSet"]
            : translation["widget.wordSets.added"];

    return (
        <div
            className={cn(
                "bg-[#292929] flex flex-col",
                "border border-transparent transition-colors duration-200",
                styles.card,
                onOpen && "cursor-pointer",
                showRemoveState && "border-[#C62828]"
            )}
            onClick={handleCardClick}
            onMouseEnter={() => setIsHovered(true)}
            onMouseLeave={() => setIsHovered(false)}
        >
            <div
                className={cn(
                    "w-full flex items-center justify-center overflow-hidden",
                    styles.cover
                )}
                style={coverStyle}
            >
                {set.imageUrl
                    ? <img src={set.imageUrl} alt="" className="w-full h-full object-cover"/>
                    : <span>{getCategoryEmoji(set.category)}</span>
                }
            </div>

            <div>
                <div className={cn("text-white leading-[1.2] mb-[2px] sm:mb-[4px]", styles.name)}>
                    {set.name}
                </div>
                <div className={cn("text-[#606060] tracking-[-0.13px]", styles.wordCount)}>
                    {set.wordCount} {translation["widget.wordSets.words"]}
                </div>
            </div>

            <div
                className={cn("text-[#A5A5A5] overflow-hidden", styles.description)}
                style={{
                    display: "-webkit-box",
                    WebkitLineClamp: 2,
                    WebkitBoxOrient: "vertical",
                }}
            >
                {set.shortDescription}
            </div>

            <div className={cn("flex flex-wrap", styles.badgeGap)}>
                <span className={cn("font-medium uppercase", styles.badge, DIFFICULTY_BADGE[set.difficulty])}>
                    {capitalize(set.difficulty)}
                </span>
                <span className={cn("font-medium uppercase bg-[#3E3D3D] text-[#A5A5A5]", styles.badge)}>
                    {capitalize(set.category)}
                </span>
            </div>

            <button
                type="button"
                onClick={handleButtonClick}
                disabled={isAdding}
                className={cn(
                    "w-full mt-auto transition-colors duration-200 flex items-center justify-center gap-[6px]",
                    "border border-transparent",
                    styles.button,
                    buttonClasses,
                    isAdding && "opacity-70 cursor-not-allowed"
                )}
            >
                {isAdding && <Spinner size={14}/>}
                {!isAdding && isAdded && !showRemoveState && <span aria-hidden>✓</span>}
                {buttonText}
            </button>
        </div>
    );
});
