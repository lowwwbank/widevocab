import {type FC, useEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {Header, WordSetCard, WordSetDetails} from "@/widgets";
import {ConfirmDelete} from "@/widgets/WordSetDetails";
import {MoveLeftIcon} from "@/shared/icons";
import {useTranslate, useWordSets} from "@/shared/hooks";
import type {Difficulty} from "@/shared/api/wordSets";
import {NAVIGATION} from "@/const";

const DIFFICULTY_VALUES: Difficulty[] = ["BEGINNER", "INTERMEDIATE", "ADVANCED"];
const CATEGORY_VALUES: string[] = [
    "general",
    "travel",
    "food",
    "business",
    "academic",
    "technology",
    "health",
    "sports",
];

const DIFFICULTY_ACTIVE_CLASSES: Record<Difficulty, string> = {
    BEGINNER: "border-[#43A047] text-[#43A047] hover:bg-[rgba(67,160,71,0.12)]",
    INTERMEDIATE: "border-[#F96443] text-[#F96443] hover:bg-[rgba(249,100,67,0.12)]",
    ADVANCED: "border-[#C62828] text-[#C62828] hover:bg-[rgba(198,40,40,0.12)]",
};

const DIFFICULTY_DOT_COLOR: Record<Difficulty, string> = {
    BEGINNER: "#43A047",
    INTERMEDIATE: "#F96443",
    ADVANCED: "#C62828",
};

const DIFFICULTY_LEGEND_KEY: Record<Difficulty, string> = {
    BEGINNER: "widget.wordSets.legend.beginner",
    INTERMEDIATE: "widget.wordSets.legend.intermediate",
    ADVANCED: "widget.wordSets.legend.advanced",
};

const ALL_ACTIVE_CLASSES = "border-[#A5A5A5] text-white hover:bg-[rgba(255,255,255,0.06)]";
const CATEGORY_ACTIVE_CLASSES = "border-[#F96443] text-[#F96443] hover:bg-[rgba(249,100,67,0.12)]";
const INACTIVE_CLASSES = "border-[#656565] text-[#E4E4E4] hover:border-[#A5A5A5] hover:text-white";

const capitalize = (value: string): string =>
    value ? value.charAt(0).toUpperCase() + value.slice(1).toLowerCase() : value;

interface IFilterButtonProps {
    label: string;
    isActive: boolean;
    activeClasses: string;
    onClick: () => void;
}

const FilterButton: FC<IFilterButtonProps> = ({label, isActive, activeClasses, onClick}) => (
    <button
        type="button"
        onClick={onClick}
        className={cn(
            "flex-shrink-0 whitespace-nowrap inline-flex items-center justify-center",
            "bg-[#292929] rounded-[10px] border",
            "h-[28px] lg:h-[32px]",
            "px-3 lg:px-[14px]",
            "text-[12px] lg:text-[14px]",
            "transition-colors duration-200 cursor-pointer",
            isActive ? activeClasses : INACTIVE_CLASSES,
        )}
    >
        {label}
    </button>
);

export const WordSetsPage = observer(() => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {
        sets,
        pagination,
        filters,
        loading,
        loadMore,
        setFilter,
        removeSet,
    } = useWordSets();

    const [openSetId, setOpenSetId] = useState<number | null>(null);
    const [confirmSetId, setConfirmSetId] = useState<number | null>(null);

    useEffect(() => {
        if (confirmSetId === null) return;
        document.body.style.overflow = "hidden";
        return () => {
            document.body.style.overflow = "auto";
        };
    }, [confirmSetId]);

    const confirmSet = confirmSetId !== null
        ? sets.find((s) => s.id === confirmSetId) ?? null
        : null;

    const isEmpty = !loading && sets.length === 0;
    const showLoadMore = !pagination.last && sets.length > 0;

    const handleToggleDifficulty = async (value: Difficulty) => {
        const current = filters.difficulty;
        const next = current.includes(value)
            ? current.filter((d) => d !== value)
            : [...current, value];
        await setFilter({difficulty: next, category: filters.category});
    };

    const handleClearDifficulty = async () => {
        if (filters.difficulty.length === 0) return;
        await setFilter({difficulty: [], category: filters.category});
    };

    const handleToggleCategory = async (value: string) => {
        const current = filters.category;
        const next = current.includes(value)
            ? current.filter((c) => c !== value)
            : [...current, value];
        await setFilter({difficulty: filters.difficulty, category: next});
    };

    const handleClearCategory = async () => {
        if (filters.category.length === 0) return;
        await setFilter({difficulty: filters.difficulty, category: []});
    };

    const handleConfirmDelete = async () => {
        if (confirmSetId === null) return;
        const id = confirmSetId;
        setConfirmSetId(null);
        await removeSet(id);
    };

    return (
        <div className="w-full min-h-screen bg-[#1D1A1A]">
            <div className="w-full pt-[20px] mb-[20px]">
                <Header/>
            </div>

            <div className="container pb-[40px] sm:pb-[60px]">
                <button
                    type="button"
                    onClick={() => navigate(NAVIGATION.LK)}
                    className={cn(
                        "flex items-center gap-1.5 sm:gap-2",
                        "text-[#A5A5A5] hover:text-white transition-colors duration-200",
                        "text-[13px] sm:text-[14px] mb-4 sm:mb-6 cursor-pointer"
                    )}
                >
                    <MoveLeftIcon size={16}/>
                    {translation["widget.wordSets.backToMain"]}
                </button>

                <h1 className="text-white text-[22px] sm:text-[30px] leading-tight mb-1 sm:mb-1.5">
                    {translation["widget.wordSets.catalogTitle"]}
                </h1>
                <p className="text-[12px] text-[#606060] tracking-[-0.13px] mb-5 sm:mb-8">
                    {translation["widget.wordSets.catalogSubtitle"]}
                </p>

                <div
                    className={cn(
                        "flex flex-col gap-3 mb-5 sm:mb-8",
                        "sm:grid sm:grid-cols-[auto_1fr] sm:gap-x-3 sm:gap-y-3"
                    )}
                >
                    <span
                        className={cn(
                            "text-[12px] text-[#606060]",
                            "sm:text-[13px] sm:self-start sm:flex sm:items-center sm:h-[28px]",
                            "lg:text-[14px] lg:h-[32px]"
                        )}
                    >
                        {translation["widget.wordSets.filter.difficulty"]}
                    </span>
                    <div
                        className={cn(
                            "flex gap-2 sm:flex-wrap",
                            "overflow-x-auto sm:overflow-visible pb-1 sm:pb-0",
                            "[&::-webkit-scrollbar]:hidden [scrollbar-width:none]"
                        )}
                    >
                        <FilterButton
                            label={translation["widget.wordSets.filterAll"]}
                            isActive={filters.difficulty.length === 0}
                            activeClasses={ALL_ACTIVE_CLASSES}
                            onClick={() => handleClearDifficulty()}
                        />
                        {DIFFICULTY_VALUES.map((d) => (
                            <FilterButton
                                key={d}
                                label={capitalize(d)}
                                isActive={filters.difficulty.includes(d)}
                                activeClasses={DIFFICULTY_ACTIVE_CLASSES[d]}
                                onClick={() => handleToggleDifficulty(d)}
                            />
                        ))}
                    </div>

                    <span
                        className={cn(
                            "text-[12px] text-[#606060]",
                            "sm:text-[13px] sm:self-start sm:flex sm:items-center sm:h-[28px]",
                            "lg:text-[14px] lg:h-[32px]"
                        )}
                    >
                        {translation["widget.wordSets.filter.category"]}
                    </span>
                    <div
                        className={cn(
                            "flex gap-2 sm:flex-wrap",
                            "overflow-x-auto sm:overflow-visible pb-1 sm:pb-0",
                            "[&::-webkit-scrollbar]:hidden [scrollbar-width:none]"
                        )}
                    >
                        <FilterButton
                            label={translation["widget.wordSets.filterAll"]}
                            isActive={filters.category.length === 0}
                            activeClasses={ALL_ACTIVE_CLASSES}
                            onClick={() => handleClearCategory()}
                        />
                        {CATEGORY_VALUES.map((c) => (
                            <FilterButton
                                key={c}
                                label={capitalize(c)}
                                isActive={filters.category.includes(c)}
                                activeClasses={CATEGORY_ACTIVE_CLASSES}
                                onClick={() => handleToggleCategory(c)}
                            />
                        ))}
                    </div>
                </div>

                <div className="flex flex-col sm:flex-row gap-1.5 sm:gap-5 mb-5 sm:mb-6">
                    {DIFFICULTY_VALUES.map((d) => (
                        <div
                            key={d}
                            className="flex items-center gap-2 text-[12px] sm:text-[13px] text-[#A5A5A5]"
                        >
                            <div
                                className="w-[10px] h-[10px] rounded-[3px] flex-shrink-0"
                                style={{background: DIFFICULTY_DOT_COLOR[d]}}
                            />
                            {translation[DIFFICULTY_LEGEND_KEY[d]]}
                        </div>
                    ))}
                </div>

                {isEmpty ? (
                    <div
                        className={cn(
                            "mt-8 sm:mt-[60px] bg-[#292929]",
                            "rounded-[16px] sm:rounded-[20px]",
                            "py-10 px-5 sm:py-[60px] sm:px-10",
                            "flex flex-col items-center justify-center",
                            "gap-2.5 sm:gap-3"
                        )}
                    >
                        <div className="text-[36px] sm:text-[48px] opacity-50 select-none">🔍</div>
                        <div className="text-[14px] sm:text-[16px] text-[#A5A5A5] text-center leading-[1.4]">
                            {translation["widget.wordSets.emptyState"]}
                        </div>
                    </div>
                ) : (
                    <>
                        <div
                            className={cn(
                                "grid gap-3 sm:gap-5",
                                "grid-cols-2 md:grid-cols-3 xl:grid-cols-4"
                            )}
                        >
                            {sets.map((set) => (
                                <WordSetCard
                                    key={set.id}
                                    set={set}
                                    variant="catalog"
                                    onOpen={() => setOpenSetId(set.id)}
                                    onRemove={() => setConfirmSetId(set.id)}
                                />
                            ))}
                        </div>

                        {showLoadMore && (
                            <div className="flex justify-center pt-6 sm:pt-[30px]">
                                <button
                                    type="button"
                                    onClick={() => loadMore()}
                                    disabled={loading}
                                    className={cn(
                                        "w-full bg-transparent text-white",
                                        "border border-[#656565] rounded-[10px]",
                                        "py-[11px] px-4 text-[14px]",
                                        "transition-opacity duration-200 hover:opacity-85",
                                        "cursor-pointer",
                                        "disabled:opacity-60 disabled:cursor-not-allowed"
                                    )}
                                >
                                    {loading
                                        ? translation["widget.wordSets.loadMoreLoading"]
                                        : translation["widget.wordSets.loadMore"]}
                                </button>
                            </div>
                        )}
                    </>
                )}
            </div>

            <WordSetDetails
                isOpen={openSetId !== null}
                setId={openSetId}
                onClose={() => setOpenSetId(null)}
            />

            <ConfirmDelete
                isOpen={confirmSetId !== null && confirmSet !== null}
                setName={confirmSet?.name ?? ""}
                onCancel={() => setConfirmSetId(null)}
                onConfirm={handleConfirmDelete}
            />
        </div>
    );
});
