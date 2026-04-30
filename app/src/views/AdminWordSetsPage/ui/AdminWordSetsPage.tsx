import {type FC, useState} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {ConfirmDeleteSetModal, Header, LoadingMainScreen} from "@/widgets";
import {AdminWordSetCard} from "@/widgets/AdminWordSetCard";
import {CustomSelect} from "@/shared/ui";
import {MoveLeftIcon} from "@/shared/icons";
import {useCatalogWordSet, useProfile, useTranslate} from "@/shared/hooks";
import type {Category, Difficulty, ICatalogWordSetSummary} from "@/shared/api/catalogWordSets";
import {NAVIGATION} from "@/const";

const fillTemplate = (template: string | undefined, value: string): string =>
    (template ?? "").replace(/\{0\}/g, value);

const DIFFICULTY_VALUES: Difficulty[] = ["BEGINNER", "INTERMEDIATE", "ADVANCED"];
const CATEGORY_VALUES: Category[] = [
    "General",
    "Travel",
    "Food",
    "Business",
    "Academic",
    "Technology",
    "Health",
    "Sports",
];

const DIFFICULTY_ACTIVE_CLASSES: Record<Difficulty, string> = {
    BEGINNER: "border-[#43A047] text-[#43A047] hover:bg-[rgba(67,160,71,0.12)]",
    INTERMEDIATE: "border-[#F96443] text-[#F96443] hover:bg-[rgba(249,100,67,0.12)]",
    ADVANCED: "border-[#C62828] text-[#C62828] hover:bg-[rgba(198,40,40,0.12)]",
};

const ALL_ACTIVE_CLASSES = "border-[#A5A5A5] text-white hover:bg-[rgba(255,255,255,0.06)]";
const CATEGORY_ACTIVE_CLASSES = "border-[#F96443] text-[#F96443] hover:bg-[rgba(249,100,67,0.12)]";
const INACTIVE_CLASSES = "border-[#656565] text-[#E4E4E4] hover:border-[#A5A5A5] hover:text-white";

const PAIR_ALL = "all";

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

export const AdminWordSetsPage = observer(() => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const {
        sets,
        filters,
        filteredSets,
        totalCount,
        loadingList,
        setFilter,
        resetFilters,
        deleteSet,
    } = useCatalogWordSet();

    const [confirmDeleteSet, setConfirmDeleteSet] = useState<ICatalogWordSetSummary | null>(null);

    const handleConfirmDelete = async () => {
        if (!confirmDeleteSet) return;
        const id = confirmDeleteSet.id;
        const result = await deleteSet(id);
        if (result?.ok) {
            setConfirmDeleteSet(null);
        }
    };

    const allStudyLangs = Array.from(new Set([
        ...Object.keys(profile?.studyLanguages ?? {}),
        ...(profile?.nativeLanguage ? [profile.nativeLanguage] : []),
    ]));
    const allNativeLangs = Object.keys(profile?.nativeLanguages ?? {});

    const pairOptions = [
        {value: PAIR_ALL, label: translation["admin.wordSets.filters.allPairs"]},
        ...allStudyLangs.flatMap((s) =>
            allNativeLangs
                .filter((n) => n !== s)
                .map((n) => ({
                    value: `${s}|${n}`,
                    label: `${s.toUpperCase()} → ${n.toUpperCase()}`,
                }))
        ),
    ];

    const pairValue = filters.studyLanguage && filters.nativeLanguage
        ? `${filters.studyLanguage}|${filters.nativeLanguage}`
        : PAIR_ALL;

    const handlePairChange = (value: string) => {
        if (value === PAIR_ALL) {
            setFilter({studyLanguage: null, nativeLanguage: null});
            return;
        }
        const [s, n] = value.split("|");
        setFilter({studyLanguage: s, nativeLanguage: n});
    };

    const handleToggleDifficulty = (value: Difficulty) => {
        const current = filters.difficulty;
        const next = current.includes(value)
            ? current.filter((d) => d !== value)
            : [...current, value];
        setFilter({difficulty: next});
    };

    const handleClearDifficulty = () => {
        if (filters.difficulty.length === 0) return;
        setFilter({difficulty: []});
    };

    const handleToggleCategory = (value: Category) => {
        const current = filters.category;
        const next = current.includes(value)
            ? current.filter((c) => c !== value)
            : [...current, value];
        setFilter({category: next});
    };

    const handleClearCategory = () => {
        if (filters.category.length === 0) return;
        setFilter({category: []});
    };

    const isLoading = loadingList && sets.length === 0;
    const isEmpty = !isLoading && totalCount === 0;
    const isFilteredEmpty = !isLoading && totalCount > 0 && filteredSets.length === 0;
    const isFiltered = filteredSets.length !== sets.length;

    if (isLoading) {
        return <LoadingMainScreen/>;
    }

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

                <div className={cn(
                    "flex flex-col gap-4 mb-5 sm:mb-[30px]",
                    "sm:flex-row sm:items-start sm:justify-between sm:gap-5"
                )}>
                    <div className="flex flex-col gap-1.5">
                        <span className={cn(
                            "self-start inline-flex items-center gap-1.5",
                            "px-[10px] py-1 rounded-[6px]",
                            "bg-[rgba(249,100,67,0.12)] border border-[rgba(249,100,67,0.3)]",
                            "text-[10px] sm:text-[11px] font-medium text-[#F96443]",
                            "tracking-[0.3px] uppercase"
                        )}>
                            <span className="w-[5px] h-[5px] sm:w-[6px] sm:h-[6px] bg-[#F96443] rounded-full"/>
                            {translation["admin.badge.title"]}
                        </span>
                        <h1 className="text-white text-[22px] sm:text-[30px] leading-tight">
                            {translation["admin.wordSets.title"]}
                        </h1>
                        <p className="text-[12px] sm:text-[14px] text-[#A5A5A5] tracking-[-0.13px] leading-[1.4]">
                            {translation["admin.wordSets.subtitle"]}
                        </p>
                    </div>
                    <button
                        type="button"
                        onClick={() => navigate(NAVIGATION.ADMIN_WORD_SET_NEW)}
                        className={cn(
                            "w-full sm:w-auto flex-shrink-0",
                            "inline-flex items-center justify-center gap-2",
                            "bg-[#F96443] text-white rounded-[10px]",
                            "px-5 py-[11px] text-[14px]",
                            "hover:opacity-90 transition-opacity duration-200 cursor-pointer"
                        )}
                    >
                        <span aria-hidden className="text-[17px] leading-none">+</span>
                        {translation["admin.wordSets.create"]}
                    </button>
                </div>

                <div className="flex flex-col gap-3 mb-3 sm:mb-4">
                    <CustomSelect
                        label={translation["admin.wordSets.filters.languagePair"]}
                        value={pairValue}
                        options={pairOptions}
                        onChange={handlePairChange}
                        className="w-full sm:max-w-[260px]"
                    />
                </div>

                <div className={cn(
                    "flex flex-col gap-3 mb-5 sm:mb-6",
                    "sm:grid sm:grid-cols-[auto_1fr] sm:gap-x-3 sm:gap-y-3"
                )}>
                    <span className={cn(
                        "text-[12px] text-[#606060]",
                        "sm:text-[13px] sm:self-start sm:flex sm:items-center sm:h-[28px]",
                        "lg:text-[14px] lg:h-[32px]"
                    )}>
                        {translation["admin.wordSets.filters.difficulty"]}
                    </span>
                    <div className={cn(
                        "flex gap-2 sm:flex-wrap",
                        "overflow-x-auto sm:overflow-visible pb-1 sm:pb-0",
                        "[&::-webkit-scrollbar]:hidden [scrollbar-width:none]"
                    )}>
                        <FilterButton
                            label={translation["admin.wordSets.filters.all"]}
                            isActive={filters.difficulty.length === 0}
                            activeClasses={ALL_ACTIVE_CLASSES}
                            onClick={handleClearDifficulty}
                        />
                        {DIFFICULTY_VALUES.map((d) => (
                            <FilterButton
                                key={d}
                                label={translation[`catalog.difficulty.${d.toLowerCase()}`]}
                                isActive={filters.difficulty.includes(d)}
                                activeClasses={DIFFICULTY_ACTIVE_CLASSES[d]}
                                onClick={() => handleToggleDifficulty(d)}
                            />
                        ))}
                    </div>

                    <span className={cn(
                        "text-[12px] text-[#606060]",
                        "sm:text-[13px] sm:self-start sm:flex sm:items-center sm:h-[28px]",
                        "lg:text-[14px] lg:h-[32px]"
                    )}>
                        {translation["admin.wordSets.filters.category"]}
                    </span>
                    <div className={cn(
                        "flex gap-2 sm:flex-wrap",
                        "overflow-x-auto sm:overflow-visible pb-1 sm:pb-0",
                        "[&::-webkit-scrollbar]:hidden [scrollbar-width:none]"
                    )}>
                        <FilterButton
                            label={translation["admin.wordSets.filters.all"]}
                            isActive={filters.category.length === 0}
                            activeClasses={ALL_ACTIVE_CLASSES}
                            onClick={handleClearCategory}
                        />
                        {CATEGORY_VALUES.map((c) => (
                            <FilterButton
                                key={c}
                                label={translation[`catalog.category.${c.toLowerCase()}`]}
                                isActive={filters.category.includes(c)}
                                activeClasses={CATEGORY_ACTIVE_CLASSES}
                                onClick={() => handleToggleCategory(c)}
                            />
                        ))}
                    </div>
                </div>

                {!isEmpty && (
                    <div className="text-[11px] sm:text-[12px] text-[#606060] tracking-[-0.13px] mb-4 sm:mb-5">
                        {fillTemplate(translation["admin.wordSets.totalCount"], String(totalCount))}
                        {isFiltered && (
                            <>
                                {" · "}
                                {fillTemplate(translation["admin.wordSets.totalCountFiltered"], String(filteredSets.length))}
                            </>
                        )}
                    </div>
                )}

                {isEmpty && (
                    <div className={cn(
                        "mt-6 sm:mt-[40px] bg-[#292929]",
                        "rounded-[16px] sm:rounded-[20px]",
                        "py-10 px-5 sm:py-[60px] sm:px-10",
                        "flex flex-col items-center justify-center",
                        "gap-2.5 sm:gap-3.5 text-center"
                    )}>
                        <div className="text-[36px] sm:text-[48px] opacity-50 select-none leading-none">📦</div>
                        <h2 className="text-[16px] sm:text-[18px] text-white leading-[1.3]">
                            {translation["admin.wordSets.empty.title"]}
                        </h2>
                        <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.5] max-w-[380px]">
                            {translation["admin.wordSets.empty.subtitle"]}
                        </p>
                        <button
                            type="button"
                            onClick={() => navigate(NAVIGATION.ADMIN_WORD_SET_NEW)}
                            className={cn(
                                "mt-2 inline-flex items-center justify-center gap-2",
                                "bg-[#F96443] text-white rounded-[10px]",
                                "px-5 py-[10px] text-[14px]",
                                "hover:opacity-90 transition-opacity duration-200 cursor-pointer"
                            )}
                        >
                            <span aria-hidden className="text-[17px] leading-none">+</span>
                            {translation["admin.wordSets.empty.cta"]}
                        </button>
                    </div>
                )}

                {isFilteredEmpty && (
                    <div className={cn(
                        "mt-6 sm:mt-[40px] bg-[#292929]",
                        "rounded-[16px] sm:rounded-[20px]",
                        "py-10 px-5 sm:py-[60px] sm:px-10",
                        "flex flex-col items-center justify-center",
                        "gap-2.5 sm:gap-3.5 text-center"
                    )}>
                        <div className="text-[36px] sm:text-[48px] opacity-50 select-none leading-none">🔍</div>
                        <h2 className="text-[16px] sm:text-[18px] text-white leading-[1.3]">
                            {translation["admin.wordSets.emptyFiltered.title"]}
                        </h2>
                        <p className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.5] max-w-[380px]">
                            {translation["admin.wordSets.emptyFiltered.subtitle"]}
                        </p>
                        <button
                            type="button"
                            onClick={() => resetFilters()}
                            className={cn(
                                "mt-2 inline-flex items-center justify-center",
                                "bg-transparent text-white border border-[#656565] rounded-[10px]",
                                "px-5 py-[10px] text-[14px]",
                                "hover:border-[#A5A5A5] transition-colors duration-200 cursor-pointer"
                            )}
                        >
                            {translation["admin.wordSets.emptyFiltered.cta"]}
                        </button>
                    </div>
                )}

                {!isEmpty && !isFilteredEmpty && (
                    <div className={cn(
                        "grid gap-3 sm:gap-5",
                        "grid-cols-2 md:grid-cols-3 xl:grid-cols-4"
                    )}>
                        {filteredSets.map((set) => (
                            <AdminWordSetCard
                                key={set.id}
                                set={set}
                                onEdit={(id) => navigate(NAVIGATION.ADMIN_WORD_SET_EDIT(id))}
                                onDelete={(s) => setConfirmDeleteSet(s)}
                            />
                        ))}
                    </div>
                )}
            </div>

            <ConfirmDeleteSetModal
                set={confirmDeleteSet}
                onClose={() => setConfirmDeleteSet(null)}
                onConfirm={handleConfirmDelete}
            />
        </div>
    );
});
