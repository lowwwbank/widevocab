import type {FC} from "react";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    onStart: () => void;
}

export const EmptyLeaderboard: FC<IProps> = ({onStart}) => {
    const {translation} = useTranslate();

    return (
        <div
            className={cn(
                "bg-[#292929] rounded-[16px] sm:rounded-[20px]",
                "px-5 py-10 sm:px-10 sm:py-14",
                "flex flex-col items-center justify-center text-center",
                "gap-3 sm:gap-4",
            )}
        >
            <div
                className="text-[56px] sm:text-[72px] opacity-60 select-none"
                aria-hidden
            >
                🏆
            </div>
            <h2 className="text-white text-[20px] sm:text-[24px]">
                {translation["leaderboard.empty.totalZero.title"]}
            </h2>
            <p className="text-[#A5A5A5] text-[13px] sm:text-[15px] leading-[1.4] max-w-[440px]">
                {translation["leaderboard.empty.totalZero.subtitle"]}
            </p>
            <button
                type="button"
                onClick={onStart}
                className={cn(
                    "mt-2 px-6 py-2.5 rounded-[10px]",
                    "bg-[#F96443] text-white text-[14px] sm:text-[16px]",
                    "transition-opacity duration-150 hover:opacity-90 cursor-pointer",
                )}
            >
                {translation["leaderboard.empty.totalZero.cta"]}
            </button>
        </div>
    );
};
