export interface ILeagueSummary {
    id: number;
    name: string;
    color: string;
    icon: string;
}

export interface ILeaderboardEntry {
    rank: number;
    userId: number;
    name: string;
    avatarUrl: string | null;
    xp: number;
}

export interface IMyRanking {
    inWeeklyRanking: boolean;
    rank: number | null;
    xp: number;
    inTop: boolean;
}

export interface ILeaderboard {
    league: ILeagueSummary;
    viewingCurrentLeague: boolean;
    participantsCount: number;
    weekStart: string;
    weekEnd: string;
    secondsUntilReset: number;
    topEntries: ILeaderboardEntry[];
    windowEntries: ILeaderboardEntry[];
    myRanking: IMyRanking;
}

export interface IMyCard {
    league: ILeagueSummary;
    inWeeklyRanking: boolean;
    rank: number | null;
    weeklyXp: number;
    totalXp: number;
    pendingLeagueNotification: ILeagueSummary | null;
}

export interface ILeagueInfo {
    id: number;
    name: string;
    minTotalXp: number;
    color: string;
    icon: string;
}

export interface ILeagues {
    currentLeagueId: number;
    totalXp: number;
    leagues: ILeagueInfo[];
    xpToNextLeague: number | null;
    nextLeagueId: number | null;
}

export interface INotificationSeenResponse {
    ok: boolean;
}
