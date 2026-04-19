import {useEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {WordSetCard} from "@/widgets/WordSetCard";
import {WordSetDetails} from "@/widgets/WordSetDetails";
import {useTranslate, useWordSets} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

export const WordSetPreview = observer(() => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {previewSets, fetchPreviewSets} = useWordSets();
    const [openSetId, setOpenSetId] = useState<number | null>(null);
    const [isReady, setIsReady] = useState(previewSets.length > 0);

    useEffect(() => {
        if (previewSets.length === 0 && !isReady) {
            fetchPreviewSets().finally(() => setIsReady(true));
        }
    }, [previewSets.length, isReady, fetchPreviewSets]);

    const isEmpty = isReady && previewSets.length === 0;

    return (
        <section className="w-full">
            <div className="container">
                <div className="flex items-center justify-between gap-3 mb-4 sm:mb-5">
                    <div className="flex flex-col gap-[3px] min-w-0">
                        <h2 className="text-white text-[18px] sm:text-[20px] leading-tight">
                            {translation["widget.wordSets.title"]}
                        </h2>
                        <p className="text-[12px] text-[#606060] tracking-[-0.13px] truncate">
                            {translation["widget.wordSets.subtitle"]}
                        </p>
                    </div>
                    {!isEmpty && (
                        <button
                            type="button"
                            onClick={() => navigate(NAVIGATION.WORD_SETS)}
                            className={cn(
                                "flex-shrink-0 inline-flex items-center justify-center gap-1.5",
                                "bg-[#292929] border border-[#656565] rounded-[10px]",
                                "h-[34px] sm:h-[37px] px-3 sm:px-4",
                                "text-[13px] sm:text-[14px] text-[#E4E4E4]",
                                "transition-colors duration-200 cursor-pointer",
                                "hover:border-[#A5A5A5] hover:text-white"
                            )}
                        >
                            <span className="whitespace-nowrap">
                                {translation["widget.wordSets.seeAll"]}
                            </span>
                            <span aria-hidden className="text-[16px] leading-none">→</span>
                        </button>
                    )}
                </div>

                {isEmpty ? (
                    <div
                        className={cn(
                            "bg-[#292929]",
                            "rounded-[16px] sm:rounded-[20px]",
                            "py-8 px-5 sm:py-10 sm:px-8",
                            "flex flex-col items-center justify-center",
                            "gap-2 sm:gap-2.5"
                        )}
                    >
                        <div className="text-[36px] sm:text-[44px] opacity-50 select-none" aria-hidden>
                            📚
                        </div>
                        <div className="text-[13px] sm:text-[15px] text-[#A5A5A5] text-center leading-[1.4]">
                            {translation["widget.wordSets.previewEmpty"]}
                        </div>
                    </div>
                ) : (
                    <div
                        className={cn(
                            "flex gap-3 sm:gap-4 pb-2",
                            "overflow-x-auto",
                            "[&::-webkit-scrollbar]:hidden [scrollbar-width:none]"
                        )}
                    >
                        {previewSets.map((set) => (
                            <WordSetCard
                                key={set.id}
                                set={set}
                                variant="dashboard"
                                onOpen={() => setOpenSetId(set.id)}
                            />
                        ))}
                    </div>
                )}
            </div>

            <WordSetDetails
                isOpen={openSetId !== null}
                setId={openSetId}
                onClose={() => setOpenSetId(null)}
            />
        </section>
    );
});
