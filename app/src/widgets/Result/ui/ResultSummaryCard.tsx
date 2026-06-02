import type {FC} from "react";
import {useTranslate} from "@/shared/hooks";
import {computeAccuracy} from "./accuracy";
import {ScoreRing} from "./ScoreRing";

interface IProps {
    earnedXp: number;
    wordsCount: number;
    perfectWordsCount: number;
    cleanWordsCount: number;
    acceptableWordsCount: number;
    dirtyWordsCount: number;
}

interface IStatBlockProps {
    value: number;
    label: string;
    valueColor: string;
}

const StatBlock: FC<IStatBlockProps> = ({value, label, valueColor}) => (
    <div className="flex flex-col justify-between gap-2 min-h-[66px] sm:min-h-[78px]
        py-[9px] px-2 sm:py-3 sm:px-2.5
        rounded-[10px] border border-[rgba(255,255,255,0.12)] bg-[rgba(0,0,0,0.12)]">
        <strong className="text-[20px] sm:text-[24px] leading-none font-bold" style={{color: valueColor}}>
            {value}
        </strong>
        <span className="text-[11px] sm:text-[12px] leading-[1.15] text-[#A5A5A5]">{label}</span>
    </div>
);

export const ResultSummaryCard: FC<IProps> = ({
    earnedXp, wordsCount, perfectWordsCount, cleanWordsCount, acceptableWordsCount, dirtyWordsCount,
}) => {
    const {translation} = useTranslate();
    const cleanWords = perfectWordsCount + cleanWordsCount;
    const wordsWithMistakes = acceptableWordsCount + dirtyWordsCount;
    const accuracy = computeAccuracy(cleanWords, wordsWithMistakes);
    return (
        <section
            className="p-[14px] sm:p-[18px] border rounded-[14px] shadow-[0_24px_60px_rgba(0,0,0,0.34)]"
            style={{
                borderColor: accuracy.accent,
                background: `linear-gradient(180deg, ${accuracy.accentBgStrong}, ${accuracy.accentBgSoft}), rgba(41, 41, 41, 0.86)`,
            }}
        >
            <div className="flex items-center justify-between gap-4 mb-4">
                <strong className="text-[#43A047] font-bold leading-none text-[38px] sm:text-[48px]">
                    +{earnedXp} XP
                </strong>
                <ScoreRing percentage={accuracy.percentage} accent={accuracy.accent} />
            </div>
            <div className="grid grid-cols-3 gap-[7px] sm:gap-[10px]">
                <StatBlock
                    value={wordsCount}
                    label={translation["widget.Result.stats.words"]}
                    valueColor="#5C93FF"
                />
                <StatBlock
                    value={cleanWords}
                    label={translation["widget.Result.stats.cleanWords"]}
                    valueColor="#43A047"
                />
                <StatBlock
                    value={wordsWithMistakes}
                    label={translation["widget.Result.stats.wordsWithMistakes"]}
                    valueColor={wordsWithMistakes > 0 ? "#F96443" : "#FFFFFF"}
                />
            </div>
        </section>
    );
};
