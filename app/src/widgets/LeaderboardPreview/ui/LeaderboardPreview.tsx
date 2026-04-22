import {type FC, useMemo} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {LeagueBadge} from "@/shared/ui";
import {useLeaderboard, useTranslate} from "@/shared/hooks";
import {NAVIGATION} from "@/const";

const formatNumber = (value: number): string =>
    value.toLocaleString("ru-RU").replace(/\u00A0/g, " ");

const hexToRgba = (hex: string, alpha: number): string => {
    const h = hex.replace("#", "");
    const r = parseInt(h.slice(0, 2), 16);
    const g = parseInt(h.slice(2, 4), 16);
    const b = parseInt(h.slice(4, 6), 16);
    return `rgba(${r},${g},${b},${alpha})`;
};

interface IRankSentenceProps {
    template: string;
    rank: number;
    xp: number;
}

const RankSentence: FC<IRankSentenceProps> = ({template, rank, xp}) => {
    const rankToken = `#${rank}`;
    const xpToken = `${formatNumber(xp)} XP`;

    const {head, afterRank, afterXp} = useMemo(() => {
        const normalized = template
            .replace(/#\{0\}/g, "{0}")
            .replace(/\{1\} XP/g, "{1}");
        const [before = "", middle = "", after = ""] = normalized.split(/\{0\}|\{1\}/);
        return {head: before, afterRank: middle, afterXp: after};
    }, [template]);

    return (
        <span className="text-[#E4E4E4]">
            {head}
            <strong className="text-white font-medium">{rankToken}</strong>
            {afterRank}
            <strong className="text-[#43A047] font-medium">{xpToken}</strong>
            {afterXp}
        </span>
    );
};

export const LeaderboardPreview = observer(() => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {miniCard, leagues} = useLeaderboard();

    if (miniCard === null) return null;

    const isNewUser = miniCard.totalXp === 0 && miniCard.weeklyXp === 0;

    const decorBackground = `radial-gradient(circle at top right, ${hexToRgba(miniCard.league.color, 0.06)}, transparent 60%)`;

    const handleOpen = () => navigate(NAVIGATION.LEADERBOARD);

    if (isNewUser) {
        return (
            <section className="w-full">
                <div className="container">
                    <div
                        className={cn(
                            "relative overflow-hidden",
                            "w-full sm:w-[408px]",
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

    const renderProgressLabel = () => {
        if (!leagues || !nextInfo || leagues.xpToNextLeague === null) {
            return (
                <span className="text-[#E4E4E4]">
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
                <span className="text-[#E4E4E4]">{before}</span>
                <strong className="text-white font-medium">{formattedXp}</strong>
                <span className="text-[#E4E4E4]">{after}</span>
            </>
        );
    };

    const rankSentenceTemplate = translation["widget.leaderboardPreview.rankAndXp"] ?? "";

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
                        "relative overflow-hidden",
                        "w-full sm:w-[408px]",
                        "bg-[#303030]",
                        "rounded-[12px] sm:rounded-[20px]",
                        "p-4 sm:p-5",
                        "flex flex-col gap-3.5 sm:gap-[14px]",
                        "cursor-pointer transition-colors duration-150",
                        "hover:bg-[#353535] active:bg-[#353535]",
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
                        <div className="flex flex-col gap-0.5 min-w-0 flex-1">
                            <span
                                className={cn(
                                    "text-[10px] sm:text-[11px]",
                                    "text-[#606060] uppercase",
                                    "tracking-[0.5px] sm:tracking-[0.4px]",
                                )}
                            >
                                {translation["widget.leaderboardPreview.yourLeague"]}
                            </span>
                            <span className="text-[18px] sm:text-[20px] text-white leading-[1.1]">
                                {miniCard.league.name}
                            </span>
                        </div>
                    </div>

                    <div
                        className={cn(
                            "relative z-[1] sm:hidden",
                            "grid grid-cols-[1fr_1px_1fr] gap-3",
                            "py-2.5",
                            "border-y border-[#2a2a2a]",
                        )}
                    >
                        <div className="flex flex-col gap-0.5">
                            <span className="text-[18px] text-white font-medium leading-[1.1]">
                                <span className="text-[#A5A5A5] font-normal">#</span>
                                {miniCard.rank}
                            </span>
                            <span className="text-[11px] text-[#E4E4E4] tracking-[-0.13px]">
                                {translation["leaderboard.hero.rank"]}
                            </span>
                        </div>
                        <div aria-hidden className="bg-[#2a2a2a]" />
                        <div className="flex flex-col gap-0.5">
                            <span className="text-[18px] text-[#43A047] font-medium leading-[1.1]">
                                {formatNumber(miniCard.weeklyXp)} XP
                            </span>
                            <span className="text-[11px] text-[#E4E4E4] tracking-[-0.13px]">
                                {translation["leaderboard.hero.weeklyXp"]}
                            </span>
                        </div>
                    </div>

                    {leagues !== null && (
                        <div className="relative z-[1] sm:hidden flex flex-col gap-1.5">
                            <div className="flex justify-between items-baseline gap-2 text-[12px]">
                                <span>{renderProgressLabel()}</span>
                                {nextInfo && leagues.xpToNextLeague !== null && (
                                    <span className="text-[#606060] text-[11px] flex-shrink-0">
                                        {Math.round(progressPercent)}%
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

                    <div className="relative z-[1] hidden sm:block text-[16px] leading-[1.3]">
                        <RankSentence
                            template={rankSentenceTemplate}
                            rank={miniCard.rank}
                            xp={miniCard.weeklyXp}
                        />
                    </div>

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
