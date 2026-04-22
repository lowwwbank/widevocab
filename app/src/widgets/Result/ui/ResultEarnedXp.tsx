import {type FC} from "react";
import {useNavigate} from "react-router-dom";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const fillTemplate = (template: string | undefined, value: string): string =>
    (template ?? "").replace(/\{0\}/g, value);

const formatNumber = (value: number): string =>
    value.toLocaleString("ru-RU").replace(/\u00A0/g, " ");

interface IProps {
    earnedXp: number;
    perfectBonus: boolean;
}

export const ResultEarnedXp: FC<IProps> = ({earnedXp}) => {
    const {translation} = useTranslate();
    const navigate = useNavigate();

    if (earnedXp <= 0) return null;

    const label = fillTemplate(
        translation["widget.resultEarnedXp.label"],
        formatNumber(earnedXp),
    );

    const handleOpen = () => navigate(NAVIGATION.LEADERBOARD);

    return (
        <div
            className={cn(
                "w-full flex items-center gap-3 sm:gap-4",
                "bg-[rgba(67,160,71,0.12)]",
                "border border-[#43A047]",
                "rounded-[10px]",
                "px-3.5 py-2.5 sm:px-4 sm:py-3",
            )}
        >
            <span className="flex-1 text-[16px] sm:text-[18px] text-[#43A047] font-medium leading-none">
                {label}
            </span>
            <button
                type="button"
                onClick={handleOpen}
                className={cn(
                    "text-[12px] sm:text-[14px] text-white",
                    "hover:text-[#F96443] transition-colors duration-150",
                    "cursor-pointer flex-shrink-0",
                )}
            >
                {translation["widget.resultEarnedXp.openLeaderboard"]}
            </button>
        </div>
    );
};
