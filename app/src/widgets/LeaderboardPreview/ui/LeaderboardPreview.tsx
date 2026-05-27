import {observer} from "mobx-react-lite";
import {useNavigate} from "react-router-dom";
import {cn} from "@heroui/react";
import {LeagueBadge} from "@/shared/ui";
import {useLeaderboard, useTranslate} from "@/shared/hooks";
import {hexToRgba} from "@/shared/utils/leagues";
import {NAVIGATION} from "@/const";

const formatNumber = (value: number): string =>
    value.toLocaleString("ru-RU").replace(/\u00A0/g, " ");

export const LeaderboardPreview = observer(() => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {miniCard, leagues} = useLeaderboard();

    if (miniCard === null) return null;

    const isTotalZero = miniCard.totalXp === 0;

    const decorBackground = `radial-gradient(circle at top right, ${hexToRgba(miniCard.league.color, 0.06)}, transparent 60%)`;

    const handleOpen = () => navigate(NAVIGATION.LEADERBOARD);

    if (isTotalZero) {
        return (
            <section className="w-full">
                <div className="container">
                    <div
                        className={cn(
                            "relative overflow-hidden w-full",
                            "bg-[#303030]",
                            "rounded-[12px] sm:rounded-[20px]",
                            "py-8 px-5 sm:py-10 sm:px-8",
                            "flex flex-col items-center justify-center",
                            "gap-2 sm:gap-2.5",
                        )}
                    >
                        <div className="text-[36px] sm:text-[44px] opacity-50 select-none" aria-hidden>
                            🏆
                        </div>
                        <div className="text-[13px] sm:text-[15px] text-[#A5A5A5] text-center leading-[1.4]">
                            {translation["leaderboard.emptyNew"]}
                        </div>
                    </div>
                </div>
            </section>
        );
    }

    const currentInfo = leagues?.leagues.find((item) => item.id === leagues.currentLeagueId);
    const nextInfo = leagues && leagues.nextLeagueId
        ? leagues.leagues.find((item) => item.id === leagues.nextLeagueId)
        : null;

    const currentMin = currentInfo?.minTotalXp ?? 0;
    const progressPercent = leagues && nextInfo
        ? Math.max(
              0,
              Math.min(
                  100,
                  ((leagues.totalXp - currentMin) / (nextInfo.minTotalXp - currentMin)) * 100,
              ),
          )
        : 100;

    const progressBackground = nextInfo
        ? `linear-gradient(90deg, ${miniCard.league.color}, ${nextInfo.color})`
        : miniCard.league.color;

    const renderRankSummary = () => {
        if (!miniCard.inWeeklyRanking) {
            return (
                <span className="text-[#A5A5A5]">
                    {translation["widget.leaderboardPreview.notParticipating"]}
                </span>
            );
        }
        const template = translation["widget.leaderboardPreview.rankAndXp"] ?? "";
        const formattedXp = `${formatNumber(miniCard.weeklyXp)} XP`;
        const normalized = template
            .replace(/#\{0\}/g, "%%RANK%%")
            .replace(/\{1\} XP/g, "%%XP%%");
        const [beforeRank = "", afterRank = ""] = normalized.split("%%RANK%%");
        const [betweenRankAndXp = "", afterXp = ""] = afterRank.split("%%XP%%");
        return (
            <>
                {beforeRank && <span className="text-[#A5A5A5]">{beforeRank}</span>}
                <span className="text-white font-medium">#{miniCard.rank}</span>
                {betweenRankAndXp && <span className="text-[#A5A5A5]">{betweenRankAndXp}</span>}
                <span className="text-[#43A047] font-medium">{formattedXp}</span>
                {afterXp && <span className="text-[#A5A5A5]">{afterXp}</span>}
            </>
        );
    };

    const renderProgressRemaining = () => {
        if (!leagues || !nextInfo || leagues.xpToNextLeague === null) {
            return (
                <span className="text-[#A5A5A5]">
                    {translation["leaderboard.hero.progressMaxed"]}
                </span>
            );
        }
        const template = translation["leaderboard.hero.progressText"] ?? "";
        const formattedXp = `${formatNumber(leagues.xpToNextLeague)} XP`;
        const normalized = template
            .replace(/\{0\} XP/g, "{0}")
            .replace(/\{1\}/g, nextInfo.name);
        const [before = "", after = ""] = normalized.split("{0}");
        return (
            <>
                <span className="text-[#A5A5A5]">{before}</span>
                <strong className="text-white font-medium">{formattedXp}</strong>
                <span className="text-[#A5A5A5]">{after}</span>
            </>
        );
    };

    return (
        <section className="w-full">
            <div className="container">
                <div
                    role="button"
                    tabIndex={0}
                    onClick={handleOpen}
                    onKeyDown={(e) => {
                        if (e.key === "Enter" || e.key === " ") {
                            e.preventDefault();
                            handleOpen();
                        }
                    }}
                    className={cn(
                        "relative overflow-hidden w-full",
                        "bg-[#303030]",
                        "rounded-[12px] sm:rounded-[20px]",
                        "p-4 sm:p-5",
                        "flex flex-col gap-3.5 sm:gap-4",
                        "cursor-pointer",
                        "focus:outline-none focus-visible:ring-2 focus-visible:ring-[#656565]",
                    )}
                >
                    <div
                        aria-hidden
                        className="absolute inset-0 pointer-events-none"
                        style={{background: decorBackground}}
                    />

                    <div className="relative z-[1] flex items-center gap-3 sm:gap-[14px]">
                        <LeagueBadge
                            leagueId={miniCard.league.id}
                            size="medium"
                            className="sm:hidden"
                        />
                        <LeagueBadge
                            leagueId={miniCard.league.id}
                            size="large"
                            className="hidden sm:flex"
                        />
                        <div className="flex flex-col gap-1 min-w-0 flex-1">
                            <span className="text-[18px] sm:text-[20px] text-white leading-[1.1]">
                                {miniCard.league.name}
                            </span>
                            <span className="text-[12px] sm:text-[13px] leading-[1.2]">
                                {renderRankSummary()}
                            </span>
                        </div>
                    </div>

                    {leagues !== null && (
                        <div className="relative z-[1] flex flex-col gap-1.5">
                            <div className="flex justify-between items-baseline gap-2 text-[12px] sm:text-[13px]">
                                <span className="leading-[1.2]">
                                    {renderProgressRemaining()}
                                </span>
                                {nextInfo && leagues.xpToNextLeague !== null && (
                                    <span className="text-[#43A047] text-[11px] sm:text-[12px] flex-shrink-0 font-medium">
                                        {formatNumber(Math.max(0, leagues.totalXp - currentMin))}
                                        {" / "}
                                        {formatNumber(nextInfo.minTotalXp - currentMin - 1)} XP
                                    </span>
                                )}
                            </div>
                            <div className="h-1.5 w-full bg-[#3E3D3D] rounded-[3px] overflow-hidden">
                                <div
                                    className="h-full rounded-[3px] transition-[width] duration-300"
                                    style={{
                                        width: `${progressPercent}%`,
                                        background: progressBackground,
                                    }}
                                />
                            </div>
                        </div>
                    )}

                    <button
                        type="button"
                        onClick={(e) => {
                            e.stopPropagation();
                            handleOpen();
                        }}
                        className={cn(
                            "relative z-[1] w-full",
                            "inline-flex items-center justify-center",
                            "px-3 py-2 sm:py-[8px]",
                            "bg-transparent text-white",
                            "text-[13px] sm:text-[14px]",
                            "border border-[#656565] rounded-[10px]",
                            "transition-colors duration-150",
                            "hover:border-[#A5A5A5] cursor-pointer",
                        )}
                    >
                        {translation["widget.leaderboardPreview.openLeaderboard"]}
                    </button>
                </div>
            </div>
        </section>
    );
});
