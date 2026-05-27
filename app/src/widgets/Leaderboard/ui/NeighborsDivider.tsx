import type {FC} from "react";
import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    onJumpToMe?: () => void;
}

export const NeighborsDivider: FC<IProps> = observer(({onJumpToMe}) => {
    const {translation} = useTranslate();

    return (
        <div className="flex items-center gap-[10px] sm:gap-3 my-3 sm:my-4 mx-1 sm:mx-0">
            <div className="flex-1 h-px bg-[#303030]" />

            {onJumpToMe ? (
                <button
                    type="button"
                    onClick={onJumpToMe}
                    className={cn(
                        "sm:hidden inline-flex items-center gap-1",
                        "text-[11px] text-[#A5A5A5]",
                        "active:text-white transition-colors cursor-pointer",
                    )}
                >
                    <span>{translation["leaderboard.neighbors.jumpToMe"]}</span>
                    <span aria-hidden className="text-[10px]">↓</span>
                </button>
            ) : (
                <span
                    className={cn(
                        "sm:hidden text-[10px] text-[#606060]",
                        "uppercase tracking-[0.4px]",
                    )}
                >
                    {translation["leaderboard.neighbors.label"]}
                </span>
            )}

            <span
                className={cn(
                    "hidden sm:inline-block",
                    "text-[12px] text-[#606060]",
                    "uppercase tracking-[-0.13px]",
                )}
            >
                {translation["leaderboard.neighbors.label"]}
            </span>

            <div className="flex-1 h-px bg-[#303030]" />
        </div>
    );
});
