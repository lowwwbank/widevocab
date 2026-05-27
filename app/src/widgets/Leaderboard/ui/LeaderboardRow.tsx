import type {FC} from "react";
import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    rank: number;
    name: string;
    avatarUrl: string | null;
    xp: number;
    isMe?: boolean;
}

const RANK_COLOR: Record<number, string> = {
    1: "text-[#FFD700]",
    2: "text-[#C0C0C0]",
    3: "text-[#CD7F32]",
};

const formatXp = (xp: number): string =>
    xp.toLocaleString("ru-RU").replace(/\u00A0/g, " ");

export const LeaderboardRow: FC<IProps> = observer(
    ({rank, name, avatarUrl, xp, isMe = false}) => {
        const {translation} = useTranslate();
        const firstLetter = (name?.[0] ?? "?").toUpperCase();
        const displayedName = isMe ? translation["leaderboard.row.you"] : name;
        const rankColorClass = isMe
            ? "text-[#F96443]"
            : RANK_COLOR[rank] ?? "text-white";

        return (
            <div
                className={cn(
                    "grid items-center",
                    "grid-cols-[28px_36px_1fr_auto] sm:grid-cols-[48px_40px_1fr_auto]",
                    "gap-[10px] sm:gap-4",
                    "px-3 py-[10px] sm:px-4 sm:py-3",
                    "rounded-[10px] mb-2",
                    "transition-colors duration-150",
                    isMe
                        ? "bg-[rgba(249,100,67,0.06)] border border-[#F96443]"
                        : "bg-[#303030] hover:bg-[#353535]",
                )}
            >
                <span
                    className={cn(
                        "text-[14px] sm:text-[18px] font-medium text-center",
                        rankColorClass,
                    )}
                >
                    {rank}
                </span>

                <div
                    className={cn(
                        "w-9 h-9 sm:w-10 sm:h-10",
                        "rounded-lg sm:rounded-[10px]",
                        "bg-[#3E3D3D]",
                        "flex items-center justify-center",
                        "overflow-hidden flex-shrink-0",
                    )}
                >
                    {avatarUrl ? (
                        <img
                            src={avatarUrl}
                            alt={name}
                            className="w-full h-full object-cover"
                        />
                    ) : (
                        <span className="text-[14px] sm:text-[16px] font-medium text-white">
                            {firstLetter}
                        </span>
                    )}
                </div>

                <span className="text-[14px] sm:text-[16px] text-white truncate min-w-0">
                    {displayedName}
                </span>

                <span className="text-[14px] sm:text-[16px] font-medium text-[#43A047] whitespace-nowrap">
                    {formatXp(xp)}
                    <span className="ml-[3px] sm:ml-1 text-[11px] sm:text-[12px] font-normal text-[#A5A5A5]">
                        {translation["leaderboard.row.xpUnit"]}
                    </span>
                </span>
            </div>
        );
    },
);
