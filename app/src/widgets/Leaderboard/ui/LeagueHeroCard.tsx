import type {FC} from "react";
import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {LeagueBadge} from "@/shared/ui";
import {useTranslate} from "@/shared/hooks";
import {hexToRgba} from "@/shared/utils/leagues";
import type {ILeaderboard, ILeagues} from "@/shared/api/leaderboard";

interface IProps {
    leaderboard: ILeaderboard;
    leagues: ILeagues;
}

const formatNumber = (value: number): string =>
    value.toLocaleString("ru-RU").replace(/\u00A0/g, " ");

export const LeagueHeroCard: FC<IProps> = observer(({leaderboard, leagues}) => {
    const {translation} = useTranslate();
    const {league, myRanking} = leaderboard;
    const {totalXp, currentLeagueId, nextLeagueId, xpToNextLeague} = leagues;

    const currentInfo = leagues.leagues.find((item) => item.id === currentLeagueId);
    const nextInfo = nextLeagueId
        ? leagues.leagues.find((item) => item.id === nextLeagueId)
        : null;

    const currentMin = currentInfo?.minTotalXp ?? 0;
    const progressPercent = nextInfo
        ? Math.max(
              0,
              Math.min(
                  100,
                  ((totalXp - currentMin) / (nextInfo.minTotalXp - currentMin)) * 100,
              ),
          )
        : 100;

    const progressBackground = nextInfo
        ? `linear-gradient(90deg, ${league.color}, ${nextInfo.color})`
        : league.color;

    const decorBackground = `radial-gradient(circle at top right, ${hexToRgba(league.color, 0.06)}, transparent 60%)`;

    const renderProgressText = () => {
        if (!nextInfo || xpToNextLeague === null) {
            return (
                <span className="text-[#E4E4E4]">
                    {translation["leaderboard.hero.progressMaxed"]}
                </span>
            );
        }
        const template = translation["leaderboard.hero.progressText"] ?? "";
        const formattedXp = `${formatNumber(xpToNextLeague)} XP`;
        const normalized = template
            .replace(/\{0\} XP/g, "{0}")
            .replace(/\{1\}/g, nextInfo.name);
        const [before = "", after = ""] = normalized.split("{0}");
        return (
            <>
                <span className="text-[#E4E4E4]">{before}</span>
                <strong className="text-white font-medium">{formattedXp}</strong>
                <span className="text-[#E4E4E4]">{after}</span>
            </>
        );
    };

    return (
        <div
            className={cn(
                "relative overflow-hidden",
                "bg-[#292929] rounded-[20px]",
                "p-5 sm:p-6",
                "flex flex-col sm:flex-row",
                "items-center",
                "gap-0 sm:gap-6",
                "text-center sm:text-left",
            )}
        >
            <div
                aria-hidden
                className="absolute inset-0 pointer-events-none"
                style={{background: decorBackground}}
            />

            <div className="relative z-[1]">
                <LeagueBadge leagueId={league.id} size="pageHero" />
            </div>

            <div
                className={cn(
                    "relative z-[1]",
                    "flex flex-col flex-1 w-full gap-[6px]",
                    "items-center sm:items-start",
                    "mt-3 sm:mt-0",
                )}
            >
                <span
                    className={cn(
                        "text-[11px] sm:text-[12px]",
                        "text-[#606060] uppercase",
                        "tracking-[0.4px] sm:tracking-[-0.13px]",
                    )}
                >
                    {translation["leaderboard.hero.yourLeague"]}
                </span>
                <h2 className="text-[26px] sm:text-[30px] text-white leading-none mt-1 sm:mt-0">
                    {league.name}
                </h2>
                <div
                    className={cn(
                        "w-full mt-[6px]",
                        "flex flex-col sm:flex-row",
                        "sm:justify-between sm:items-baseline",
                        "gap-1 sm:gap-3",
                        "text-[13px] sm:text-[14px]",
                        "items-center sm:items-baseline",
                    )}
                >
                    <span className="leading-[1.3]">
                        {renderProgressText()}
                    </span>
                    {nextInfo && xpToNextLeague !== null && (
                        <span className="text-[#43A047] text-[12px] sm:text-[13px] flex-shrink-0 font-medium whitespace-nowrap">
                            {formatNumber(Math.max(0, totalXp - currentMin))}
                            {" / "}
                            {formatNumber(nextInfo.minTotalXp - currentMin - 1)} XP
                        </span>
                    )}
                </div>

                <div className="h-2 w-full bg-[#3E3D3D] rounded-[4px] overflow-hidden mt-[14px] sm:mt-3">
                    <div
                        className="h-full rounded-[4px] transition-[width] duration-300"
                        style={{
                            width: `${progressPercent}%`,
                            background: progressBackground,
                        }}
                    />
                </div>
            </div>

            <div
                aria-hidden
                className="sm:hidden w-full h-px bg-[#303030] mt-[18px] mb-[14px]"
            />

            <div
                className={cn(
                    "relative z-[1]",
                    "flex flex-row gap-10 sm:gap-7 w-full sm:w-auto",
                    "justify-center sm:justify-start",
                    "sm:pl-6 sm:border-l sm:border-[#303030]",
                    "sm:self-center",
                )}
            >
                <div className="flex flex-col items-center sm:items-start">
                    <span className="text-[20px] sm:text-[22px] text-white font-medium leading-none">
                        {myRanking.rank !== null ? `#${myRanking.rank}` : "—"}
                    </span>
                    <span className="text-[13px] sm:text-[14px] text-[#E4E4E4] mt-1">
                        {myRanking.inWeeklyRanking
                            ? translation["leaderboard.hero.rank"]
                            : translation["leaderboard.notParticipating.title"]}
                    </span>
                </div>
                <div className="flex flex-col items-center sm:items-start">
                    <span className="text-[20px] sm:text-[22px] text-white font-medium leading-none">
                        {formatNumber(myRanking.xp)}
                    </span>
                    <span className="text-[13px] sm:text-[14px] text-[#E4E4E4] mt-1">
                        {translation["leaderboard.hero.weeklyXp"]}
                    </span>
                </div>
            </div>
        </div>
    );
});
