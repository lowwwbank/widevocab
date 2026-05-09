import {type FC, useCallback, useEffect, useRef, useState} from "react";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {Header} from "@/widgets";
import {
    CountdownTimer,
    EmptyLeaderboard,
    LeaderboardRow,
    LeagueHeroCard,
    LeaguesList,
    MyStandingCard,
    NeighborsDivider,
} from "@/widgets/Leaderboard";
import {MoveLeftIcon} from "@/shared/icons";
import {useLeaderboard, useTranslate} from "@/shared/hooks";
import {tPlural} from "@/shared/utils/plural";
import {fillTemplate} from "@/shared/utils/template";
import type {ILeaderboardEntry} from "@/shared/api/leaderboard";
import {NAVIGATION} from "@/const";

interface IListEntryProps {
    entry: ILeaderboardEntry;
    isMe: boolean;
    meRef?: (node: HTMLDivElement | null) => void;
}

const ListEntry: FC<IListEntryProps> = ({entry, isMe, meRef}) => (
    <div ref={isMe ? meRef : undefined}>
        <LeaderboardRow
            rank={entry.rank}
            name={entry.name}
            avatarUrl={entry.avatarUrl}
            xp={entry.xp}
            isMe={isMe}
        />
    </div>
);

export const LeaderboardPage = observer(() => {
    const navigate = useNavigate();
    const {translation, currentLang} = useTranslate();
    const {leaderboard, leagues, miniCard, fetchLeaderboard} = useLeaderboard();

    const [selectedLeagueId, setSelectedLeagueId] = useState<number | null>(null);

    useEffect(() => {
        if (selectedLeagueId === null && leaderboard !== null) {
            setSelectedLeagueId(leaderboard.league.id);
        }
    }, [leaderboard, selectedLeagueId]);

    const handleSelectLeague = useCallback(
        (leagueId: number) => {
            setSelectedLeagueId(leagueId);
            void fetchLeaderboard(leagueId);
        },
        [fetchLeaderboard],
    );

    const meRowRef = useRef<HTMLDivElement | null>(null);
    const setMeRef = useCallback((node: HTMLDivElement | null) => {
        meRowRef.current = node;
    }, []);

    const handleJumpToMe = () => {
        meRowRef.current?.scrollIntoView({behavior: "smooth", block: "center"});
    };

    const isTotalZero = miniCard?.totalXp === 0;
    const isReady = leaderboard !== null;

    const renderList = () => {
        if (!leaderboard) return null;
        const {topEntries, windowEntries, myRanking, viewingCurrentLeague} = leaderboard;

        if (viewingCurrentLeague === false) {
            if (topEntries.length === 0) {
                return (
                    <div
                        className={cn(
                            "py-10 px-4 flex flex-col items-center justify-center",
                            "gap-2.5 text-center",
                        )}
                    >
                        <div className="text-[36px] opacity-50 select-none">🏆</div>
                        <div className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.4]">
                            {translation["leaderboard.list.emptyLeague"]}
                        </div>
                    </div>
                );
            }
            return (
                <>
                    {topEntries.map((entry) => (
                        <ListEntry
                            key={`top-${entry.userId}`}
                            entry={entry}
                            isMe={false}
                        />
                    ))}
                </>
            );
        }

        return (
            <>
                {topEntries.map((entry) => (
                    <ListEntry
                        key={`top-${entry.userId}`}
                        entry={entry}
                        isMe={
                            myRanking.inWeeklyRanking &&
                            myRanking.inTop &&
                            entry.rank === myRanking.rank
                        }
                        meRef={setMeRef}
                    />
                ))}

                {myRanking.inWeeklyRanking && !myRanking.inTop && windowEntries.length > 0 && (
                    <>
                        <NeighborsDivider onJumpToMe={handleJumpToMe} />
                        {windowEntries.map((entry) => (
                            <ListEntry
                                key={`window-${entry.userId}`}
                                entry={entry}
                                isMe={entry.rank === myRanking.rank}
                                meRef={setMeRef}
                            />
                        ))}
                    </>
                )}

                {!myRanking.inWeeklyRanking && <MyStandingCard ref={setMeRef} />}
            </>
        );
    };

    const showEmpty =
        isReady &&
        leaderboard.viewingCurrentLeague &&
        leaderboard.myRanking.inWeeklyRanking &&
        leaderboard.topEntries.length === 0 &&
        leaderboard.windowEntries.length === 0;

    return (
        <div className="w-full min-h-screen bg-[#1D1A1A]">
            <div className="w-full pt-[20px] mb-[20px]">
                <Header />
            </div>

            <div className="container pb-[40px] sm:pb-[60px]">
                <button
                    type="button"
                    onClick={() => navigate(NAVIGATION.LK)}
                    className={cn(
                        "flex items-center gap-1.5 sm:gap-2",
                        "text-[#A5A5A5] hover:text-white transition-colors duration-200",
                        "text-[13px] sm:text-[14px] mb-4 sm:mb-6 cursor-pointer",
                    )}
                >
                    <MoveLeftIcon size={16} />
                    {translation["leaderboard.backToMain"]}
                </button>

                {isTotalZero ? (
                    <EmptyLeaderboard onStart={() => navigate(NAVIGATION.LK)} />
                ) : !isReady ? null : (
                    <>
                        <div
                            className={cn(
                                "flex flex-col sm:flex-row sm:items-end sm:justify-between",
                                "gap-3 sm:gap-4 mb-5 sm:mb-6",
                            )}
                        >
                            <div className="flex flex-col gap-1 sm:gap-1.5">
                                <h1 className="text-white text-[24px] sm:text-[30px] leading-tight">
                                    {translation["leaderboard.title"]}
                                </h1>
                                <p className="text-[12px] sm:text-[14px] text-[#606060] tracking-[-0.13px]">
                                    {translation["leaderboard.subtitle"]}
                                </p>
                            </div>

                            <CountdownTimer secondsUntilReset={leaderboard.secondsUntilReset} />
                        </div>

                        {miniCard !== null && leagues !== null && (
                            <div className="mb-5 sm:mb-5">
                                <LeagueHeroCard miniCard={miniCard} leagues={leagues} />
                            </div>
                        )}

                        {leagues !== null && (
                            <div className="lg:hidden mb-4">
                                <LeaguesList
                                    leagues={leagues}
                                    selectedLeagueId={selectedLeagueId}
                                    onSelectLeague={handleSelectLeague}
                                    variant="chips"
                                />
                            </div>
                        )}

                        <div
                            className={cn(
                                "grid gap-4 sm:gap-5",
                                leagues !== null
                                    ? "grid-cols-1 lg:grid-cols-[1fr_360px]"
                                    : "grid-cols-1",
                            )}
                        >
                            <div
                                className={cn(
                                    "bg-[#292929] rounded-[16px] sm:rounded-[20px]",
                                    "p-4 sm:p-5",
                                )}
                            >
                                <div className="flex items-baseline justify-between gap-3 mb-3 sm:mb-4">
                                    <h3 className="text-white text-[16px] sm:text-[20px]">
                                        {fillTemplate(translation["leaderboard.list.topOfWeek"], leaderboard.league.name)}
                                    </h3>
                                    {(leaderboard.viewingCurrentLeague
                                        ? leaderboard.myRanking.inWeeklyRanking
                                        : leaderboard.participantsCount > 0) && (
                                        <span className="text-[12px] text-[#606060] tracking-[-0.13px] whitespace-nowrap">
                                            {tPlural(
                                                translation,
                                                currentLang,
                                                "leaderboard.list.participants",
                                                leaderboard.participantsCount,
                                            )}
                                        </span>
                                    )}
                                </div>

                                {showEmpty ? (
                                    <div
                                        className={cn(
                                            "py-10 px-4 flex flex-col items-center justify-center",
                                            "gap-2.5 text-center",
                                        )}
                                    >
                                        <div className="text-[36px] opacity-50 select-none">🏆</div>
                                        <div className="text-[13px] sm:text-[14px] text-[#A5A5A5] leading-[1.4]">
                                            {translation["leaderboard.empty"]}
                                        </div>
                                    </div>
                                ) : (
                                    <div>{renderList()}</div>
                                )}
                            </div>

                            {leagues !== null && (
                                <div className="hidden lg:block">
                                    <LeaguesList
                                        leagues={leagues}
                                        selectedLeagueId={selectedLeagueId}
                                        onSelectLeague={handleSelectLeague}
                                        variant="sidebar"
                                    />
                                </div>
                            )}
                        </div>
                    </>
                )}
            </div>
        </div>
    );
});
