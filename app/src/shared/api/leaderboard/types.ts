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

export interface IMyEntry {
    rank: number;
    xp: number;
    inTop: boolean;
}

export interface ILeaderboard {
    league: ILeagueSummary;
    weekStart: string;
    weekEnd: string;
    secondsUntilReset: number;
    topEntries: ILeaderboardEntry[];
    windowEntries: ILeaderboardEntry[];
    myEntry: IMyEntry;
}

export interface IMyCard {
    league: ILeagueSummary;
    rank: number;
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
