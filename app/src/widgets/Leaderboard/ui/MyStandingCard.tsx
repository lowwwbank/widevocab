import {forwardRef} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {useProfile, useTranslate} from "@/shared/hooks";

export const MyStandingCard = observer(
    forwardRef<HTMLDivElement>((_, ref) => {
        const {translation} = useTranslate();
        const {profile} = useProfile();
        const firstLetter = (profile?.name?.[0] ?? "?").toUpperCase();

        return (
            <div ref={ref} className="mt-3 sm:mt-4">
                <div
                    className={cn(
                        "grid items-center",
                        "grid-cols-[28px_36px_1fr_auto] sm:grid-cols-[48px_40px_1fr_auto]",
                        "gap-[10px] sm:gap-4",
                        "px-3 py-[10px] sm:px-4 sm:py-3",
                        "rounded-[10px]",
                        "bg-[rgba(249,100,67,0.06)] border border-[#F96443]",
                    )}
                >
                    <span className="text-[14px] sm:text-[18px] font-medium text-center text-[#606060]">
                        —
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
                        {profile?.avatarUrl ? (
                            <img
                                src={profile.avatarUrl}
                                alt={profile.name}
                                className="w-full h-full object-cover"
                            />
                        ) : (
                            <span className="text-[14px] sm:text-[16px] font-medium text-white">
                                {firstLetter}
                            </span>
                        )}
                    </div>
                    <div className="flex flex-col min-w-0">
                        <span className="text-[14px] sm:text-[16px] text-white truncate">
                            {translation["leaderboard.row.you"]}
                        </span>
                        <span className="text-[11px] sm:text-[12px] text-[#A5A5A5] truncate">
                            {translation["leaderboard.row.notParticipating"]}
                        </span>
                    </div>
                    <span className="text-[14px] sm:text-[16px] font-medium text-[#606060] whitespace-nowrap">
                        0
                        <span className="ml-[3px] sm:ml-1 text-[11px] sm:text-[12px] font-normal text-[#A5A5A5]">
                            {translation["leaderboard.row.xpUnit"]}
                        </span>
                    </span>
                </div>
                <p
                    className={cn(
                        "mt-2 sm:mt-3 px-3 sm:px-1",
                        "text-[12px] text-[#A5A5A5] leading-[1.4] text-center sm:text-left",
                    )}
                >
                    {translation["leaderboard.notParticipating.subtitle"]}
                </p>
            </div>
        );
    }),
);
