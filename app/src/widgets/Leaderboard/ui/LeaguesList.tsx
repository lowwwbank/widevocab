import type {FC} from "react";
import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {LeagueBadge} from "@/shared/ui";
import {useTranslate} from "@/shared/hooks";
import type {ILeagueInfo, ILeagues} from "@/shared/api/leaderboard";

interface IProps {
    leagues: ILeagues;
}

const formatNumber = (value: number): string =>
    value.toLocaleString("ru-RU").replace(/\u00A0/g, " ");

export const LeaguesList: FC<IProps> = observer(({leagues}) => {
    const {translation} = useTranslate();
    const sorted = [...leagues.leagues].sort(
        (a, b) => a.minTotalXp - b.minTotalXp,
    );

    const renderRange = (
        league: ILeagueInfo,
        next: ILeagueInfo | undefined,
        isCurrent: boolean,
    ): string => {
        if (!next) {
            const template = translation["leaderboard.leagues.xpMin"] ?? "";
            return template.replace(/\{0\}/g, formatNumber(league.minTotalXp));
        }
        const maxValue = next.minTotalXp - 1;
        const templateKey = isCurrent
            ? "leaderboard.leagues.xpRangeWithCurrent"
            : "leaderboard.leagues.xpRange";
        let out = (translation[templateKey] ?? "")
            .replace(/\{0\}/g, formatNumber(league.minTotalXp))
            .replace(/\{1\}/g, formatNumber(maxValue));
        if (isCurrent) {
            out = out.replace(/\{2\}/g, formatNumber(leagues.totalXp));
        }
        return out;
    };

    return (
        <div className="bg-[#292929] rounded-[20px] p-5">
            <h3 className="text-[16px] sm:text-[20px] text-white">
                {translation["leaderboard.leagues.title"]}
            </h3>
            <p className="hidden sm:block text-[12px] text-[#606060] mt-1 mb-4">
                {translation["leaderboard.leagues.subtitle"]}
            </p>

            <div className="flex flex-col gap-[6px] mt-3 sm:mt-0">
                {sorted.map((league, idx) => {
                    const next = sorted[idx + 1];
                    const isCurrent = league.id === leagues.currentLeagueId;
                    const isPassed =
                        !isCurrent && leagues.totalXp >= league.minTotalXp;
                    const isLocked =
                        !isCurrent && leagues.totalXp < league.minTotalXp;

                    return (
                        <div
                            key={league.id}
                            className={cn(
                                "flex items-center gap-3 p-3 rounded-[10px]",
                                "transition-colors",
                                isCurrent
                                    ? "bg-[rgba(249,100,67,0.06)] border border-[#F96443]"
                                    : "bg-[#303030]",
                                isLocked && "opacity-[0.55]",
                            )}
                        >
                            <LeagueBadge leagueId={league.id} size="medium" />

                            <div className="flex flex-col flex-1 min-w-0 gap-[2px]">
                                <span className="text-[14px] sm:text-[16px] text-white truncate">
                                    {league.name}
                                </span>
                                <span className="text-[12px] text-[#606060] tracking-[-0.13px] truncate">
                                    {renderRange(league, next, isCurrent)}
                                </span>
                            </div>

                            {isCurrent ? (
                                <span
                                    className={cn(
                                        "text-[10px] font-medium uppercase tracking-[0.4px]",
                                        "text-[#F96443] border border-[#F96443]",
                                        "rounded-[5px] px-2 py-[3px]",
                                        "flex-shrink-0",
                                    )}
                                >
                                    {translation["leaderboard.leagues.youAreHere"]}
                                </span>
                            ) : isPassed ? (
                                <span
                                    className="text-[14px] text-[#43A047] flex-shrink-0"
                                    aria-hidden
                                >
                                    ✓
                                </span>
                            ) : (
                                <span
                                    className="text-[14px] text-[#606060] flex-shrink-0"
                                    aria-hidden
                                >
                                    🔒
                                </span>
                            )}
                        </div>
                    );
                })}
            </div>
        </div>
    );
});
