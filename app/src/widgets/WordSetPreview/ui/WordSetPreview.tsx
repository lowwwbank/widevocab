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

    useEffect(() => {
        if (previewSets.length === 0) {
            fetchPreviewSets();
        }
    }, [previewSets.length, fetchPreviewSets]);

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
                </div>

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
            </div>

            <WordSetDetails
                isOpen={openSetId !== null}
                setId={openSetId}
                onClose={() => setOpenSetId(null)}
            />
        </section>
    );
});
