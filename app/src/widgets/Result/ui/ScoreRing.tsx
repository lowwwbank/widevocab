import type {FC} from "react";

interface IProps {
    percentage: number;
    accent: string;
}

export const ScoreRing: FC<IProps> = ({percentage, accent}) => {
    const background =
        `radial-gradient(circle at center, #1f1f1f 0 56%, transparent 57%),` +
        ` conic-gradient(${accent} 0 ${percentage}%, rgba(255,255,255,0.12) ${percentage}% 100%)`;
    return (
        <div
            className="rounded-full flex items-center justify-center font-bold flex-shrink-0
                w-[64px] h-[64px] text-[14px] sm:w-[76px] sm:h-[76px] sm:text-[17px]"
            style={{color: accent, background}}
            aria-label={`${percentage}%`}
        >
            {percentage}%
        </div>
    );
};
