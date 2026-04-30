import {type FC, type ReactNode} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {CustomSelect, type CustomSelectOption, Spinner} from "@/shared/ui";
import {useTranslate} from "@/shared/hooks";
import {getCategoryEmoji} from "@/shared/utils/categoryEmoji";
import type {Category, Difficulty} from "@/shared/api/catalogWordSets";

export interface IFormMetadata {
    name: string;
    shortDescription: string;
    fullDescription: string;
    studyLanguage: string;
    nativeLanguage: string;
    difficulty: Difficulty;
    category: Category;
}

export type FormErrors = Partial<Record<keyof IFormMetadata, string>>;

interface IProps {
    mode: "create" | "edit";
    metadata: IFormMetadata;
    onMetadataChange: (next: IFormMetadata) => void;
    studyLanguages: Record<string, string>;
    nativeLanguages: Record<string, string>;
    errors: FormErrors;
    isDirty: boolean;
    saving: boolean;
    canSubmit: boolean;
    onSubmit: () => void;
    onCancel: () => void;
    children?: ReactNode;
}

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

const DIFFICULTY_DOT_COLOR: Record<Difficulty, string> = {
    BEGINNER: "#43A047",
    INTERMEDIATE: "#F96443",
    ADVANCED: "#C62828",
};

const buildLangOption = (code: string, name: string): CustomSelectOption => ({
    value: code,
    label: (
        <span className="inline-flex items-center gap-2">
            <span className="bg-[#3E3D3D] rounded-[5px] px-1.5 py-0.5 text-[10px] font-medium tracking-[0.3px] uppercase">
                {code}
            </span>
            {name}
        </span>
    ),
});

export const AdminWordSetForm: FC<IProps> = observer(({
    mode,
    metadata,
    onMetadataChange,
    studyLanguages,
    nativeLanguages,
    errors,
    isDirty,
    saving,
    canSubmit,
    onSubmit,
    onCancel,
    children,
}) => {
    const {translation} = useTranslate();
    const isEdit = mode === "edit";
    const langPairLocked = isEdit;

    const handleChange = <K extends keyof IFormMetadata>(key: K, value: IFormMetadata[K]) => {
        onMetadataChange({...metadata, [key]: value});
    };

    const studyLangOptions: CustomSelectOption[] = Object.entries(studyLanguages)
        .map(([code, name]) => buildLangOption(code, name));

    const nativeLangOptions: CustomSelectOption[] = Object.entries(nativeLanguages)
        .map(([code, name]) => buildLangOption(code, name));

    const difficultyOptions: CustomSelectOption[] = DIFFICULTY_VALUES.map((d) => ({
        value: d,
        label: (
            <span className="inline-flex items-center gap-2">
                <span
                    className="w-2 h-2 rounded-full flex-shrink-0"
                    style={{background: DIFFICULTY_DOT_COLOR[d]}}
                />
                {translation[`catalog.difficulty.${d.toLowerCase()}`]}
            </span>
        ),
    }));

    const categoryOptions: CustomSelectOption[] = CATEGORY_VALUES.map((c) => ({
        value: c,
        label: (
            <span className="inline-flex items-center gap-2">
                <span className="text-base leading-none">{getCategoryEmoji(c.toLowerCase())}</span>
                {translation[`catalog.category.${c.toLowerCase()}`]}
            </span>
        ),
    }));

    return (
        <div className={cn(
            "bg-[#292929] rounded-[12px] sm:rounded-[20px]",
            "p-4 sm:p-[30px]",
            "flex flex-col gap-6 sm:gap-7"
        )}>
            <section className="flex flex-col gap-4">
                <div className="flex justify-between items-center gap-4 pb-3 border-b border-[#303030]">
                    <h2 className="text-[16px] sm:text-[18px] text-white leading-[1.2] font-normal">
                        {translation["admin.wordSetForm.section.meta"]}
                    </h2>
                    {isEdit && isDirty && (
                        <span className={cn(
                            "inline-flex items-center gap-1.5 self-start flex-shrink-0",
                            "px-[10px] py-1 rounded-[6px]",
                            "bg-[rgba(249,100,67,0.08)] border border-[rgba(249,100,67,0.25)]",
                            "text-[10px] sm:text-[11px] text-[#F96443] tracking-[0.3px]"
                        )}>
                            <span className="w-[5px] h-[5px] bg-[#F96443] rounded-full"/>
                            {translation["admin.wordSetForm.dirtyIndicator"]}
                        </span>
                    )}
                </div>

                <div className="flex flex-col gap-1.5">
                    <label className="text-[12px] text-[#A5A5A5] tracking-[-0.13px]">
                        {translation["admin.wordSetForm.name"]}
                    </label>
                    <input
                        type="text"
                        value={metadata.name}
                        onChange={(e) => handleChange("name", e.target.value)}
                        className={cn(
                            "bg-transparent border rounded-xl px-4 py-2.5",
                            "text-[14px] text-white",
                            "transition-colors focus:outline-none",
                            errors.name
                                ? "border-[#C62828]"
                                : "border-[#656565] focus:border-white"
                        )}
                    />
                    {errors.name && (
                        <span className="text-[11px] text-[#C62828]">{errors.name}</span>
                    )}
                </div>

                <div className="flex flex-col gap-1.5">
                    <label className="text-[12px] text-[#A5A5A5] tracking-[-0.13px]">
                        {translation["admin.wordSetForm.shortDescription"]}
                    </label>
                    <textarea
                        value={metadata.shortDescription}
                        onChange={(e) => handleChange("shortDescription", e.target.value)}
                        className={cn(
                            "bg-transparent border rounded-xl px-4 py-2.5",
                            "text-[14px] text-white leading-[1.4] resize-y min-h-[44px]",
                            "transition-colors focus:outline-none",
                            errors.shortDescription
                                ? "border-[#C62828]"
                                : "border-[#656565] focus:border-white"
                        )}
                    />
                    {errors.shortDescription && (
                        <span className="text-[11px] text-[#C62828]">{errors.shortDescription}</span>
                    )}
                </div>

                <div className="flex flex-col gap-1.5">
                    <label className="text-[12px] text-[#A5A5A5] tracking-[-0.13px]">
                        {translation["admin.wordSetForm.fullDescription"]}
                    </label>
                    <textarea
                        value={metadata.fullDescription}
                        onChange={(e) => handleChange("fullDescription", e.target.value)}
                        className={cn(
                            "bg-transparent border rounded-xl px-4 py-2.5",
                            "text-[14px] text-white leading-[1.4] resize-y min-h-[100px]",
                            "transition-colors focus:outline-none",
                            errors.fullDescription
                                ? "border-[#C62828]"
                                : "border-[#656565] focus:border-white"
                        )}
                    />
                    {errors.fullDescription && (
                        <span className="text-[11px] text-[#C62828]">{errors.fullDescription}</span>
                    )}
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
                    <div className="flex flex-col gap-1.5">
                        <CustomSelect
                            label={translation["admin.wordSetForm.studyLanguage"]}
                            value={metadata.studyLanguage}
                            options={studyLangOptions}
                            onChange={(v) => handleChange("studyLanguage", v)}
                            disabled={langPairLocked}
                        />
                        {langPairLocked && (
                            <span className="text-[11px] text-[#606060] leading-[1.4]">
                                {translation["admin.wordSetForm.languagePairLocked"]}
                            </span>
                        )}
                    </div>
                    <div className="flex flex-col gap-1.5">
                        <CustomSelect
                            label={translation["admin.wordSetForm.nativeLanguage"]}
                            value={metadata.nativeLanguage}
                            options={nativeLangOptions}
                            onChange={(v) => handleChange("nativeLanguage", v)}
                            disabled={langPairLocked}
                        />
                        {langPairLocked && (
                            <span className="text-[11px] text-[#606060] leading-[1.4]">
                                {translation["admin.wordSetForm.languagePairLocked"]}
                            </span>
                        )}
                    </div>
                </div>
                {errors.studyLanguage && (
                    <span className="text-[11px] text-[#C62828]">{errors.studyLanguage}</span>
                )}

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
                    <CustomSelect
                        label={translation["admin.wordSetForm.difficulty"]}
                        value={metadata.difficulty}
                        options={difficultyOptions}
                        onChange={(v) => handleChange("difficulty", v as Difficulty)}
                    />
                    <CustomSelect
                        label={translation["admin.wordSetForm.category"]}
                        value={metadata.category}
                        options={categoryOptions}
                        onChange={(v) => handleChange("category", v as Category)}
                    />
                </div>
            </section>

            {children}

            <div className={cn(
                "flex flex-col sm:flex-row sm:justify-between sm:items-center",
                "gap-3 sm:gap-4 pt-5 sm:pt-6 border-t border-[#303030]"
            )}>
                <p className="text-[12px] text-[#606060] leading-[1.5] sm:max-w-[380px]">
                    {translation[isEdit ? "admin.wordSetForm.audioSyncHintEdit" : "admin.wordSetForm.audioSyncHint"]}
                </p>
                <div className="flex gap-3 flex-shrink-0">
                    <button
                        type="button"
                        onClick={onCancel}
                        disabled={saving}
                        className={cn(
                            "h-[40px] px-5 rounded-[10px]",
                            "bg-transparent border border-[#D1D1D1] text-white text-[14px]",
                            "hover:bg-[rgba(255,255,255,0.06)] hover:border-white transition-colors",
                            "cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                        )}
                    >
                        {translation["admin.wordSetForm.cancel"]}
                    </button>
                    <button
                        type="button"
                        onClick={onSubmit}
                        disabled={!canSubmit || saving}
                        className={cn(
                            "h-[40px] px-5 rounded-[10px]",
                            "inline-flex items-center justify-center gap-2",
                            "bg-[#F96443] text-white text-[14px]",
                            "hover:opacity-90 transition-opacity",
                            "cursor-pointer disabled:opacity-40 disabled:cursor-not-allowed"
                        )}
                    >
                        {saving && <Spinner size={16}/>}
                        {saving
                            ? translation["admin.wordSetForm.saving"]
                            : translation["admin.wordSetForm.save"]}
                    </button>
                </div>
            </div>
        </div>
    );
});
