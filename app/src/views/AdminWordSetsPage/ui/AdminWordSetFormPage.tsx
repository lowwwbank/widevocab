import {type FC, useEffect, useMemo, useRef, useState} from "react";
import {useNavigate, useParams} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {
    AdminWordSetForm,
    type FormErrors,
    Header,
    type IFormMetadata,
    LoadingMainScreen,
    UnsavedChangesModal,
    WordsEditor,
} from "@/widgets";
import {MoveLeftIcon} from "@/shared/icons";
import {useCatalogWordSet, useProfile, useTranslate} from "@/shared/hooks";
import {tPlural} from "@/shared/utils/plural";
import {fillTemplate} from "@/shared/utils/template";
import type {
    ICatalogCreateWordSetRequest,
    ICatalogUpdateWordSetRequest,
    IWordItemRequest,
} from "@/shared/api/catalogWordSets";
import {NAVIGATION} from "@/const";

const formatDate = (iso: string): string => {
    const d = new Date(iso);
    if (isNaN(d.getTime())) return iso;
    return new Intl.DateTimeFormat(undefined, {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
    }).format(d);
};

type Mode = "create" | "edit";

interface IProps {
    mode: Mode;
}

interface IFormSnapshot {
    metadata: IFormMetadata;
    words: IWordItemRequest[];
}

const buildDefaultMetadata = (
    studyLang?: string,
    nativeLang?: string
): IFormMetadata => ({
    name: "",
    shortDescription: "",
    fullDescription: "",
    studyLanguage: studyLang ?? "en",
    nativeLanguage: nativeLang ?? "ru",
    difficulty: "BEGINNER",
    category: "General",
});

const DEFAULT_WORDS: IWordItemRequest[] = [{studyLangWord: "", userLangWord: ""}];

export const AdminWordSetFormPage: FC<IProps> = observer(({mode}) => {
    const navigate = useNavigate();
    const {id: idParam} = useParams<{id: string}>();
    const editId = mode === "edit" && idParam !== undefined ? Number(idParam) : null;

    const {translation, currentLang} = useTranslate();
    const {profile} = useProfile();
    const {
        current,
        loadingDetails,
        saving,
        fetchSet,
        createSet,
        updateSet,
        resetCurrent,
    } = useCatalogWordSet();

    const [metadata, setMetadata] = useState<IFormMetadata>(() =>
        buildDefaultMetadata(profile?.studyLanguage, profile?.nativeLanguage)
    );
    const [words, setWords] = useState<IWordItemRequest[]>(DEFAULT_WORDS);
    const [errors, setErrors] = useState<FormErrors>({});
    const [submitAttempted, setSubmitAttempted] = useState(false);
    const [showUnsavedModal, setShowUnsavedModal] = useState(false);

    const initialSnapshotRef = useRef<IFormSnapshot | null>(null);
    const sawLoadingRef = useRef(false);
    const redirectedRef = useRef(false);

    useEffect(() => {
        if (mode !== "edit" || editId === null || !Number.isFinite(editId)) return;
        fetchSet(editId);
        return () => {
            resetCurrent();
        };
    }, [mode, editId]);

    useEffect(() => {
        if (loadingDetails) sawLoadingRef.current = true;
    }, [loadingDetails]);

    useEffect(() => {
        if (mode !== "edit" || !current || editId === null || current.id !== editId) return;
        const m: IFormMetadata = {
            name: current.name,
            shortDescription: current.shortDescription,
            fullDescription: current.fullDescription ?? "",
            studyLanguage: current.studyLanguage,
            nativeLanguage: current.nativeLanguage,
            difficulty: current.difficulty,
            category: current.category,
        };
        const w: IWordItemRequest[] = current.words.map((word) => ({
            studyLangWord: word.studyLangWord,
            userLangWord: word.userLangWord,
        }));
        setMetadata(m);
        setWords(w.length > 0 ? w : DEFAULT_WORDS);
        initialSnapshotRef.current = {metadata: m, words: w.length > 0 ? w : DEFAULT_WORDS};
    }, [current, mode, editId]);

    useEffect(() => {
        if (redirectedRef.current) return;
        if (
            mode === "edit"
            && sawLoadingRef.current
            && !loadingDetails
            && (!current || (editId !== null && current.id !== editId))
        ) {
            redirectedRef.current = true;
            navigate(NAVIGATION.ADMIN_WORD_SETS);
        }
    }, [mode, loadingDetails, current, editId, navigate]);

    const isDirty = useMemo(() => {
        if (mode === "create") {
            if (metadata.name.trim()) return true;
            if (metadata.shortDescription.trim()) return true;
            if (metadata.fullDescription.trim()) return true;
            return words.some(
                (w) => w.studyLangWord.trim() !== "" || w.userLangWord.trim() !== ""
            );
        }
        if (!initialSnapshotRef.current) return false;
        return JSON.stringify({metadata, words}) !== JSON.stringify(initialSnapshotRef.current);
    }, [mode, metadata, words]);

    const isValid = useMemo(() => {
        if (!metadata.name.trim()) return false;
        if (!metadata.shortDescription.trim()) return false;
        if (!metadata.fullDescription.trim()) return false;
        if (mode === "create" && metadata.studyLanguage === metadata.nativeLanguage) return false;
        if (words.length < 1) return false;
        return words.every((w) => w.studyLangWord.trim() && w.userLangWord.trim());
    }, [metadata, words, mode]);

    const validate = (): FormErrors => {
        const errs: FormErrors = {};
        if (!metadata.name.trim()) {
            errs.name = translation["admin.wordSetForm.validation.nameRequired"];
        }
        if (!metadata.shortDescription.trim()) {
            errs.shortDescription = translation["admin.wordSetForm.validation.shortDescriptionRequired"];
        }
        if (!metadata.fullDescription.trim()) {
            errs.fullDescription = translation["admin.wordSetForm.validation.fullDescriptionRequired"];
        }
        if (mode === "create" && metadata.studyLanguage === metadata.nativeLanguage) {
            errs.studyLanguage = translation["admin.wordSetForm.validation.languagesEqual"];
        }
        return errs;
    };

    useEffect(() => {
        if (submitAttempted) setErrors(validate());
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [metadata, mode, submitAttempted]);

    useEffect(() => {
        const handler = (e: BeforeUnloadEvent) => {
            if (isDirty) {
                e.preventDefault();
                e.returnValue = "";
            }
        };
        window.addEventListener("beforeunload", handler);
        return () => window.removeEventListener("beforeunload", handler);
    }, [isDirty]);

    const studyLanguages = useMemo<Record<string, string>>(() => {
        if (!profile) return {};
        const result: Record<string, string> = {...profile.studyLanguages};
        if (profile.nativeLanguage && profile.nativeLanguages[profile.nativeLanguage]) {
            result[profile.nativeLanguage] = profile.nativeLanguages[profile.nativeLanguage];
        }
        return result;
    }, [profile]);

    const nativeLanguages = profile?.nativeLanguages ?? {};

    const handleSubmit = async () => {
        setSubmitAttempted(true);
        const errs = validate();
        setErrors(errs);
        if (Object.keys(errs).length > 0 || !isValid) return;

        const seen = new Set<string>();
        const dedupedWords = words
            .filter((w) => {
                const key = w.studyLangWord.trim().toLowerCase();
                if (!key) return false;
                if (seen.has(key)) return false;
                seen.add(key);
                return true;
            })
            .map((w) => ({
                studyLangWord: w.studyLangWord.trim(),
                userLangWord: w.userLangWord.trim(),
            }));

        if (mode === "create") {
            const req: ICatalogCreateWordSetRequest = {
                name: metadata.name.trim(),
                shortDescription: metadata.shortDescription.trim(),
                fullDescription: metadata.fullDescription.trim() || null,
                studyLanguage: metadata.studyLanguage,
                nativeLanguage: metadata.nativeLanguage,
                difficulty: metadata.difficulty,
                category: metadata.category,
                imageUrl: null,
                words: dedupedWords,
            };
            const result = await createSet(req);
            if (result) {
                initialSnapshotRef.current = {metadata, words: dedupedWords};
                navigate(NAVIGATION.ADMIN_WORD_SETS);
            }
        } else if (editId !== null) {
            const initialWords = initialSnapshotRef.current?.words ?? [];
            const wordsChanged = JSON.stringify(dedupedWords) !== JSON.stringify(initialWords);
            const req: ICatalogUpdateWordSetRequest = {
                name: metadata.name.trim(),
                shortDescription: metadata.shortDescription.trim(),
                fullDescription: metadata.fullDescription.trim() || null,
                difficulty: metadata.difficulty,
                category: metadata.category,
                imageUrl: null,
                words: wordsChanged ? dedupedWords : undefined,
            };
            const result = await updateSet(editId, req);
            if (result) {
                initialSnapshotRef.current = {metadata, words: dedupedWords};
                navigate(NAVIGATION.ADMIN_WORD_SETS);
            }
        }
    };

    const handleBack = () => {
        if (isDirty) {
            setShowUnsavedModal(true);
        } else {
            navigate(NAVIGATION.ADMIN_WORD_SETS);
        }
    };

    const handleConfirmLeave = () => {
        setShowUnsavedModal(false);
        navigate(NAVIGATION.ADMIN_WORD_SETS);
    };

    const handleStay = () => {
        setShowUnsavedModal(false);
    };

    const isEdit = mode === "edit";

    const showLoading = isEdit && (
        loadingDetails || !current || (editId !== null && current.id !== editId)
    ) && !redirectedRef.current;

    if (showLoading) {
        return <LoadingMainScreen/>;
    }

    const title = translation[isEdit ? "admin.wordSetForm.titleEdit" : "admin.wordSetForm.titleNew"];
    const headingText = isEdit && current ? current.name : title;

    return (
        <div className="w-full min-h-screen bg-[#1D1A1A]">
            <div className="w-full pt-[20px] mb-[20px]">
                <Header/>
            </div>

            <div className="container pb-[40px] sm:pb-[60px]">
                <div className="max-w-[760px] mx-auto">
                    <button
                        type="button"
                        onClick={handleBack}
                        className={cn(
                            "flex items-center gap-1.5 sm:gap-2",
                            "text-[#A5A5A5] hover:text-white transition-colors duration-200",
                            "text-[13px] sm:text-[14px] mb-3 sm:mb-4 cursor-pointer"
                        )}
                    >
                        <MoveLeftIcon size={16}/>
                        {translation["admin.wordSetForm.backToList"]}
                    </button>

                    <div className="flex flex-col gap-1.5 mb-5 sm:mb-6">
                        <span className={cn(
                            "self-start inline-flex items-center gap-1.5",
                            "px-[10px] py-1 rounded-[6px]",
                            "bg-[rgba(249,100,67,0.12)] border border-[rgba(249,100,67,0.3)]",
                            "text-[10px] sm:text-[11px] font-medium text-[#F96443]",
                            "tracking-[0.3px] uppercase"
                        )}>
                            <span className="w-[5px] h-[5px] sm:w-[6px] sm:h-[6px] bg-[#F96443] rounded-full"/>
                            {translation[isEdit ? "admin.badge.titleEdit" : "admin.badge.title"]}
                        </span>
                        <h1 className="text-white text-[22px] sm:text-[30px] leading-tight">
                            {headingText}
                        </h1>
                        {isEdit && current && (
                            <p className="text-[12px] sm:text-[14px] text-[#A5A5A5] tracking-[-0.13px] leading-[1.4]">
                                {fillTemplate(translation["admin.wordSetForm.editPageSub.created"], formatDate(current.createdAt))}
                                {" · "}
                                {tPlural(
                                    translation,
                                    currentLang,
                                    "admin.wordSetForm.editPageSub.usersCount",
                                    current.usersCount,
                                )}
                            </p>
                        )}
                    </div>

                    <AdminWordSetForm
                        mode={mode}
                        metadata={metadata}
                        onMetadataChange={setMetadata}
                        studyLanguages={studyLanguages}
                        nativeLanguages={nativeLanguages}
                        errors={submitAttempted ? errors : {}}
                        isDirty={isDirty}
                        saving={saving}
                        canSubmit={isValid}
                        onSubmit={handleSubmit}
                        onCancel={handleBack}
                    >
                        <WordsEditor
                            value={words}
                            onChange={setWords}
                            mode={mode}
                            studyLanguage={metadata.studyLanguage}
                            nativeLanguage={metadata.nativeLanguage}
                        />
                    </AdminWordSetForm>
                </div>
            </div>

            <UnsavedChangesModal
                isOpen={showUnsavedModal}
                onLeave={handleConfirmLeave}
                onStay={handleStay}
            />
        </div>
    );
});
