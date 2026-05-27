import {type FC, useCallback, useEffect, useMemo, useRef, useState} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";
import {tPlural} from "@/shared/utils/plural";
import {fillTemplate} from "@/shared/utils/template";
import {wordSetsApi} from "@/shared/api/wordSets";
import type {IWordItemRequest} from "@/shared/api/catalogWordSets";
import {CloseIcon} from "@/shared/icons";

interface IProps {
    value: IWordItemRequest[];
    onChange: (next: IWordItemRequest[]) => void;
    mode: "create" | "edit";
    studyLanguage: string;
    nativeLanguage: string;
}

type FieldKind = "study" | "translation";

interface ISpellingHintPlateProps {
    suggestion: string;
    onAccept: () => void;
    onDismiss: () => void;
    fullText: string;
    acceptTemplate: string;
    dismissLabel: string | undefined;
}

const SpellingHintPlate: FC<ISpellingHintPlateProps> = ({
    suggestion,
    onAccept,
    onDismiss,
    fullText,
    acceptTemplate,
    dismissLabel,
}) => {
    const [prefix, suffix] = fullText.includes("{0}")
        ? fullText.split("{0}")
        : ["", ""];

    return (
        <div
            role="status"
            aria-live="polite"
            className={cn(
                "flex items-center gap-1.5 pl-1.5 pr-2 py-1",
                "bg-[rgba(249,100,67,0.06)] border-l-2 border-[#F96443] rounded-r-[5px]",
                "leading-[1.3]"
            )}
        >
            <span aria-hidden className="flex-shrink-0 w-3 h-3 text-[#F96443] inline-flex items-center justify-center">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
                    <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
                    <line x1="12" y1="9" x2="12" y2="13"/>
                    <line x1="12" y1="17" x2="12.01" y2="17"/>
                </svg>
            </span>
            <span className={cn(
                "flex-1 min-w-0 overflow-hidden text-ellipsis whitespace-nowrap",
                "text-[12px] text-[#A5A5A5]"
            )}>
                <span className="hidden sm:inline">{prefix}</span>
                <button
                    type="button"
                    onClick={onAccept}
                    aria-label={fillTemplate(acceptTemplate, suggestion)}
                    className={cn(
                        "text-[12px] font-medium text-[#F96443] cursor-pointer",
                        "bg-transparent border-0 p-0",
                        "hover:underline focus:outline-none focus:underline"
                    )}
                >
                    {suggestion}
                </button>
                <span className="hidden sm:inline">{suffix}</span>
            </span>
            <button
                type="button"
                onClick={onDismiss}
                aria-label={dismissLabel}
                className={cn(
                    "flex-shrink-0 w-4 h-4 inline-flex items-center justify-center",
                    "text-[#606060] hover:text-white transition-colors"
                )}
            >
                <CloseIcon size={9}/>
            </button>
        </div>
    );
};

export const WordsEditor: FC<IProps> = observer(({value, onChange, mode, studyLanguage, nativeLanguage}) => {
    const {translation, currentLang} = useTranslate();
    const [touched, setTouched] = useState<Set<string>>(new Set());

    const valueRef = useRef(value);
    useEffect(() => {
        valueRef.current = value;
    }, [value]);

    const focusValueRef = useRef<Map<string, string>>(new Map());

    const [hints, setHints] = useState<Map<string, string>>(new Map());
    const [dismissedHints, setDismissedHints] = useState<Map<string, string>>(new Map());

    const focusKey = (idx: number, kind: FieldKind): string => `${idx}-${kind}`;

    const setHint = (key: string, value: string): void => {
        setHints((prev) => {
            const next = new Map(prev);
            next.set(key, value);
            return next;
        });
    };

    const clearHint = (key: string): void => {
        setHints((prev) => {
            if (!prev.has(key)) return prev;
            const next = new Map(prev);
            next.delete(key);
            return next;
        });
    };

    const dismissHint = (key: string, value: string): void => {
        setDismissedHints((prev) => {
            const next = new Map(prev);
            next.set(key, value);
            return next;
        });
        clearHint(key);
    };

    const isHintVisible = (idx: number, kind: FieldKind, currentValue: string): boolean => {
        const key = focusKey(idx, kind);
        const suggestion = hints.get(key);
        if (!suggestion) return false;
        if (dismissedHints.get(key) === suggestion) return false;
        return suggestion.toLowerCase() !== currentValue.trim().toLowerCase();
    };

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
        const kind: FieldKind = field === "studyLangWord" ? "study" : "translation";
        clearHint(focusKey(idx, kind));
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
        setHints(new Map());
        setDismissedHints(new Map());
    };

    const clearAll = (): void => {
        if (window.confirm(translation["admin.wordSetForm.clearAllConfirm"])) {
            onChange([{studyLangWord: "", userLangWord: ""}]);
            setTouched(new Set());
            focusValueRef.current = new Map();
            setHints(new Map());
            setDismissedHints(new Map());
        }
    };

    const handleStudyFocus = (idx: number): void => {
        const row = valueRef.current[idx];
        focusValueRef.current.set(focusKey(idx, "study"), row?.studyLangWord ?? "");
    };

    const handleStudyBlur = async (idx: number): Promise<void> => {
        markTouched(idx, "study");
        const before = (focusValueRef.current.get(focusKey(idx, "study")) ?? "").trim().toLowerCase();
        const initial = valueRef.current[idx];
        if (!initial) return;
        const query = initial.studyLangWord.trim();
        if (!query) return;
        if (query.toLowerCase() === before) return;
        if (!studyLanguage || !nativeLanguage || studyLanguage === nativeLanguage) return;
        try {
            const result = await wordSetsApi.translate({
                text: query,
                sourceLanguageCode: studyLanguage,
                targetLanguageCode: nativeLanguage,
            });
            const latest = valueRef.current;
            const target = latest[idx];
            if (!target) return;
            if (target.studyLangWord.trim().toLowerCase() !== query.toLowerCase()) return;

            const corrected = result?.correctedSource?.trim();
            if (corrected && corrected.toLowerCase() !== query.toLowerCase()) {
                setHint(focusKey(idx, "study"), corrected);
            } else {
                clearHint(focusKey(idx, "study"));
            }

            const candidate = result?.translatedText?.trim();
            if (!candidate) return;
            if (target.userLangWord.trim()) return;
            onChange(latest.map((w, i) => (i === idx ? {...w, userLangWord: candidate} : w)));
        } catch {
            // silent fail — admin сам введёт перевод
        }
    };

    const handleTranslationFocus = (idx: number): void => {
        const row = valueRef.current[idx];
        focusValueRef.current.set(focusKey(idx, "translation"), row?.userLangWord ?? "");
    };

    const handleTranslationBlur = async (idx: number): Promise<void> => {
        markTouched(idx, "translation");
        const before = (focusValueRef.current.get(focusKey(idx, "translation")) ?? "").trim().toLowerCase();
        const initial = valueRef.current[idx];
        if (!initial) return;
        const query = initial.userLangWord.trim();
        if (!query) return;
        if (query.toLowerCase() === before) return;
        if (!studyLanguage || !nativeLanguage || studyLanguage === nativeLanguage) return;
        try {
            const result = await wordSetsApi.translate({
                text: query,
                sourceLanguageCode: nativeLanguage,
                targetLanguageCode: studyLanguage,
            });
            const latest = valueRef.current;
            const target = latest[idx];
            if (!target) return;
            if (target.userLangWord.trim().toLowerCase() !== query.toLowerCase()) return;

            const corrected = result?.correctedSource?.trim();
            if (corrected && corrected.toLowerCase() !== query.toLowerCase()) {
                setHint(focusKey(idx, "translation"), corrected);
            } else {
                clearHint(focusKey(idx, "translation"));
            }

            const candidate = result?.translatedText?.trim();
            if (!candidate) return;
            if (target.studyLangWord.trim()) return;
            onChange(latest.map((w, i) => (i === idx ? {...w, studyLangWord: candidate} : w)));
        } catch {
            // silent fail — admin сам введёт слово
        }
    };

    const acceptHint = useCallback((idx: number, kind: FieldKind): void => {
        const key = focusKey(idx, kind);
        const suggestion = hints.get(key);
        if (!suggestion) return;
        const field: keyof IWordItemRequest = kind === "study" ? "studyLangWord" : "userLangWord";
        clearHint(key);
        onChange(valueRef.current.map((w, i) => (i === idx ? {...w, [field]: suggestion} : w)));
    }, [hints, onChange]);

    const dismissHintFor = useCallback((idx: number, kind: FieldKind): void => {
        const key = focusKey(idx, kind);
        const suggestion = hints.get(key);
        if (!suggestion) return;
        dismissHint(key, suggestion);
    }, [hints]);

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
                        {tPlural(translation, currentLang, "admin.wordSets.card.wordsCount", value.length)}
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
                    const acceptTemplate = translation["admin.wordSetForm.spellingHint.accept"] ?? "";
                    const dismissLabel = translation["admin.wordSetForm.spellingHint.dismiss"];
                    const fullText = translation["admin.wordSetForm.spellingHint.fullText"] ?? "";
                    const hintReady = fullText.includes("{0}");
                    const studyHintVisible = hintReady && isHintVisible(idx, "study", row.studyLangWord);
                    const transHintVisible = hintReady && isHintVisible(idx, "translation", row.userLangWord);
                    const studyHint = hints.get(focusKey(idx, "study"));
                    const transHint = hints.get(focusKey(idx, "translation"));

                    return (
                        <div
                            key={idx}
                            className={cn(
                                "grid items-start gap-2 sm:gap-3",
                                "grid-cols-[28px_1fr_1fr_28px] sm:grid-cols-[36px_1fr_1fr_32px]"
                            )}
                        >
                            <span className="text-[12px] text-[#606060] tracking-[-0.13px] text-center pt-[10px]">
                                {idx + 1}
                            </span>
                            <div className="flex flex-col gap-1 min-w-0">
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
                                {studyHintVisible && studyHint && (
                                    <SpellingHintPlate
                                        suggestion={studyHint}
                                        onAccept={() => acceptHint(idx, "study")}
                                        onDismiss={() => dismissHintFor(idx, "study")}
                                        fullText={fullText}
                                        acceptTemplate={acceptTemplate}
                                        dismissLabel={dismissLabel}
                                    />
                                )}
                            </div>
                            <div className="flex flex-col gap-1 min-w-0">
                                <input
                                    type="text"
                                    value={row.userLangWord}
                                    placeholder={translation["admin.wordSetForm.userLangWordPlaceholder"]}
                                    onChange={(e) => updateRow(idx, "userLangWord", e.target.value)}
                                    onFocus={() => handleTranslationFocus(idx)}
                                    onBlur={() => handleTranslationBlur(idx)}
                                    className={cn(
                                        "bg-transparent border rounded-[10px] px-3 py-2 w-full",
                                        "text-[14px] text-white",
                                        "transition-colors focus:outline-none focus:border-white",
                                        transEmpty
                                            ? "border-[#C62828]"
                                            : "border-[#656565]"
                                    )}
                                />
                                {transHintVisible && transHint && (
                                    <SpellingHintPlate
                                        suggestion={transHint}
                                        onAccept={() => acceptHint(idx, "translation")}
                                        onDismiss={() => dismissHintFor(idx, "translation")}
                                        fullText={fullText}
                                        acceptTemplate={acceptTemplate}
                                        dismissLabel={dismissLabel}
                                    />
                                )}
                            </div>
                            <button
                                type="button"
                                onClick={() => removeRow(idx)}
                                disabled={isOnlyRow}
                                aria-label="Remove row"
                                className={cn(
                                    "w-7 h-7 sm:w-8 sm:h-8 inline-flex items-center justify-center mt-[4px]",
                                    "text-[#A5A5A5] rounded-[8px]",
                                    "hover:text-[#C62828] hover:bg-[rgba(198,40,40,0.08)] transition-colors",
                                    "cursor-pointer",
                                    "disabled:opacity-30 disabled:cursor-not-allowed",
                                    "disabled:hover:bg-transparent disabled:hover:text-[#A5A5A5]"
                                )}
                            >
                                <CloseIcon/>
                            </button>
                        </div>
                    );
                })}
            </div>

            <button
                type="button"
                onClick={addRow}
                className={cn(
                    "w-full sm:w-auto sm:self-center inline-flex items-center justify-center gap-2",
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
