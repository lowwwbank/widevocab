import {type FC, useEffect, useMemo, useRef, useState} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import type {IWordItemRequest} from "@/shared/api/catalogWordSets";

const fillTemplate = (template: string | undefined, value: string): string =>
    (template ?? "").replace(/\{0\}/g, value);

interface IProps {
    value: IWordItemRequest[];
    onChange: (next: IWordItemRequest[]) => void;
    mode: "create" | "edit";
}

type FieldKind = "study" | "translation";

export const WordsEditor: FC<IProps> = observer(({value, onChange, mode}) => {
    const {translation} = useTranslate();
    const [touched, setTouched] = useState<Set<string>>(new Set());

    const valueRef = useRef(value);
    useEffect(() => {
        valueRef.current = value;
    }, [value]);

    const focusValueRef = useRef<Map<number, string>>(new Map());

    const duplicateMap = useMemo(() => {
        const counts = new Map<string, number>();
        value.forEach((w) => {
            const key = w.studyLangWord.trim().toLowerCase();
            if (key) counts.set(key, (counts.get(key) ?? 0) + 1);
        });
        return counts;
    }, [value]);

    const isDuplicate = (word: string): boolean => {
        const key = word.trim().toLowerCase();
        return key.length > 0 && (duplicateMap.get(key) ?? 0) > 1;
    };

    const isTouched = (idx: number, field: FieldKind): boolean =>
        touched.has(`${idx}-${field}`);

    const markTouched = (idx: number, field: FieldKind): void => {
        setTouched((prev) => {
            const next = new Set(prev);
            next.add(`${idx}-${field}`);
            return next;
        });
    };

    const updateRow = (idx: number, field: keyof IWordItemRequest, val: string): void => {
        onChange(value.map((w, i) => (i === idx ? {...w, [field]: val} : w)));
    };

    const addRow = (): void => {
        onChange([...value, {studyLangWord: "", userLangWord: ""}]);
    };

    const removeRow = (idx: number): void => {
        if (value.length <= 1) return;
        onChange(value.filter((_, i) => i !== idx));
        setTouched(new Set());
        focusValueRef.current = new Map();
    };

    const clearAll = (): void => {
        if (window.confirm(translation["admin.wordSetForm.clearAllConfirm"])) {
            onChange([{studyLangWord: "", userLangWord: ""}]);
            setTouched(new Set());
            focusValueRef.current = new Map();
        }
    };

    const handleStudyFocus = (idx: number): void => {
        const row = valueRef.current[idx];
        focusValueRef.current.set(idx, row?.studyLangWord ?? "");
    };

    const handleStudyBlur = async (idx: number): Promise<void> => {
        markTouched(idx, "study");
        const before = (focusValueRef.current.get(idx) ?? "").trim().toLowerCase();
        const initial = valueRef.current[idx];
        if (!initial) return;
        const query = initial.studyLangWord.trim();
        if (!query) return;
        if (query.toLowerCase() === before) return;
        try {
            const result = await apiService.words.search(query);
            const candidate = result?.listWords?.[0]?.translation?.trim();
            if (!candidate) return;
            const latest = valueRef.current;
            const target = latest[idx];
            if (!target) return;
            if (target.studyLangWord.trim().toLowerCase() !== query.toLowerCase()) return;
            onChange(latest.map((w, i) => (i === idx ? {...w, userLangWord: candidate} : w)));
        } catch {
            // silent fail — admin сам введёт перевод
        }
    };

    const recommendKey = mode === "edit"
        ? "admin.wordSetForm.recommendedSizeWithDuplicates"
        : "admin.wordSetForm.recommendedSize";

    return (
        <section className="flex flex-col gap-3 sm:gap-4">
            <div className="flex justify-between items-center gap-4 pb-3 border-b border-[#303030]">
                <h2 className="text-[16px] sm:text-[18px] text-white leading-[1.2] font-normal">
                    {translation["admin.wordSetForm.section.words"]}
                </h2>
                <div className="inline-flex items-center gap-3 sm:gap-4">
                    <span className="text-[12px] text-[#606060] tracking-[-0.13px]">
                        {fillTemplate(translation["admin.wordSets.card.wordsCount"], String(value.length))}
                    </span>
                    <button
                        type="button"
                        onClick={clearAll}
                        className="text-[12px] text-[#606060] hover:text-[#C62828] transition-colors cursor-pointer"
                    >
                        {translation["admin.wordSetForm.clearAll"]}
                    </button>
                </div>
            </div>

            <div className={cn(
                "grid gap-2 sm:gap-3 pb-2 border-b border-[#303030]",
                "grid-cols-[28px_1fr_1fr_28px] sm:grid-cols-[36px_1fr_1fr_32px]"
            )}>
                <span className="text-[10px] sm:text-[11px] text-[#606060] uppercase tracking-[0.5px]">#</span>
                <span className="text-[10px] sm:text-[11px] text-[#606060] uppercase tracking-[0.5px]">
                    {translation["admin.wordSetForm.tableHeader.studyLang"]}
                </span>
                <span className="text-[10px] sm:text-[11px] text-[#606060] uppercase tracking-[0.5px]">
                    {translation["admin.wordSetForm.tableHeader.translation"]}
                </span>
                <span/>
            </div>

            <div className="flex flex-col gap-2">
                {value.map((row, idx) => {
                    const studyEmpty = isTouched(idx, "study") && !row.studyLangWord.trim();
                    const transEmpty = isTouched(idx, "translation") && !row.userLangWord.trim();
                    const studyDup = isDuplicate(row.studyLangWord);
                    const isOnlyRow = value.length <= 1;

                    return (
                        <div
                            key={idx}
                            className={cn(
                                "grid items-center gap-2 sm:gap-3",
                                "grid-cols-[28px_1fr_1fr_28px] sm:grid-cols-[36px_1fr_1fr_32px]"
                            )}
                        >
                            <span className="text-[12px] text-[#606060] tracking-[-0.13px] text-center">
                                {idx + 1}
                            </span>
                            <input
                                type="text"
                                value={row.studyLangWord}
                                placeholder={translation["admin.wordSetForm.studyLangWordPlaceholder"]}
                                onChange={(e) => updateRow(idx, "studyLangWord", e.target.value)}
                                onFocus={() => handleStudyFocus(idx)}
                                onBlur={() => handleStudyBlur(idx)}
                                title={studyDup ? translation["admin.wordSetForm.duplicateWord"] : undefined}
                                className={cn(
                                    "bg-transparent border rounded-[10px] px-3 py-2 w-full",
                                    "text-[14px] text-white",
                                    "transition-colors focus:outline-none focus:border-white",
                                    studyEmpty
                                        ? "border-[#C62828]"
                                        : studyDup
                                            ? "border-[#F96443]"
                                            : "border-[#656565]"
                                )}
                            />
                            <input
                                type="text"
                                value={row.userLangWord}
                                placeholder={translation["admin.wordSetForm.userLangWordPlaceholder"]}
                                onChange={(e) => updateRow(idx, "userLangWord", e.target.value)}
                                onBlur={() => markTouched(idx, "translation")}
                                className={cn(
                                    "bg-transparent border rounded-[10px] px-3 py-2 w-full",
                                    "text-[14px] text-white",
                                    "transition-colors focus:outline-none focus:border-white",
                                    transEmpty
                                        ? "border-[#C62828]"
                                        : "border-[#656565]"
                                )}
                            />
                            <button
                                type="button"
                                onClick={() => removeRow(idx)}
                                disabled={isOnlyRow}
                                aria-label="Remove row"
                                className={cn(
                                    "w-7 h-7 sm:w-8 sm:h-8 inline-flex items-center justify-center",
                                    "text-[#A5A5A5] rounded-[8px]",
                                    "hover:text-[#C62828] hover:bg-[rgba(198,40,40,0.08)] transition-colors",
                                    "cursor-pointer",
                                    "disabled:opacity-30 disabled:cursor-not-allowed",
                                    "disabled:hover:bg-transparent disabled:hover:text-[#A5A5A5]"
                                )}
                            >
                                <svg width="12" height="12" viewBox="0 0 12 12" fill="none">
                                    <path
                                        d="M11.3719 0.857422L0.857422 11.3719M0.857422 0.857422L11.3719 11.3719"
                                        stroke="currentColor"
                                        strokeWidth="1.2"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                    />
                                </svg>
                            </button>
                        </div>
                    );
                })}
            </div>

            <button
                type="button"
                onClick={addRow}
                className={cn(
                    "w-full sm:w-auto sm:self-start inline-flex items-center justify-center gap-2",
                    "bg-transparent border border-dashed border-[#656565] rounded-[10px]",
                    "text-[14px] text-white px-4 py-[11px]",
                    "hover:border-[#F96443] hover:text-[#F96443] hover:bg-[rgba(249,100,67,0.06)]",
                    "transition-colors cursor-pointer"
                )}
            >
                <span aria-hidden className="text-[16px] leading-none">+</span>
                {translation["admin.wordSetForm.addWord"]}
            </button>

            <p className="text-[12px] text-[#606060] tracking-[-0.13px] leading-[1.4]">
                {translation[recommendKey]}
            </p>
        </section>
    );
});
