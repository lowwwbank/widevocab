import type {
    ILeaderboard,
    ILeagues,
    IMyCard,
    INotificationSeenResponse,
} from "./types";

const SILVER = {
    id: 2,
    name: "Silver",
    color: "#C0C0C0",
    icon: "🥈",
};

export const leaderboardMock: ILeaderboard = {
    league: SILVER,
    weekStart: "2026-04-20",
    weekEnd: "2026-04-26",
    secondsUntilReset: 432000,
    topEntries: [
        {rank: 1, userId: 42, name: "Alex", avatarUrl: "/uploads/avatars/alex.png", xp: 1240},
        {rank: 2, userId: 18, name: "Marina", avatarUrl: null, xp: 980},
        {rank: 3, userId: 51, name: "Dmitry", avatarUrl: "/uploads/avatars/d.png", xp: 820},
        {rank: 4, userId: 9, name: "User #9", avatarUrl: null, xp: 610},
        {rank: 5, userId: 33, name: "Elena", avatarUrl: null, xp: 540},
        {rank: 6, userId: 27, name: "Pavel", avatarUrl: null, xp: 480},
        {rank: 7, userId: 45, name: "Olga", avatarUrl: null, xp: 430},
        {rank: 8, userId: 16, name: "Sergey", avatarUrl: null, xp: 390},
        {rank: 9, userId: 22, name: "Anna", avatarUrl: null, xp: 340},
        {rank: 10, userId: 38, name: "Ivan", avatarUrl: null, xp: 310},
    ],
    windowEntries: [
        {rank: 21, userId: 11, name: "Bob", avatarUrl: null, xp: 245},
        {rank: 22, userId: 12, name: "Carol", avatarUrl: null, xp: 238},
        {rank: 23, userId: 7, name: "User #7", avatarUrl: null, xp: 230},
        {rank: 24, userId: 13, name: "Dan", avatarUrl: null, xp: 225},
    ],
    myEntry: {
        rank: 23,
        xp: 230,
        inTop: false,
    },
};

export const myCardMock: IMyCard = {
    league: SILVER,
    rank: 23,
    weeklyXp: 230,
    totalXp: 870,
    pendingLeagueNotification: null,
};

export const leaguesMock: ILeagues = {
    currentLeagueId: 2,
    totalXp: 870,
    leagues: [
        {id: 1, name: "Bronze", minTotalXp: 0, color: "#CD7F32", icon: "🥉"},
        {id: 2, name: "Silver", minTotalXp: 500, color: "#C0C0C0", icon: "🥈"},
        {id: 3, name: "Gold", minTotalXp: 2000, color: "#FFD700", icon: "🥇"},
        {id: 4, name: "Platinum", minTotalXp: 5000, color: "#5EC4DC", icon: "🔷"},
        {id: 5, name: "Master", minTotalXp: 25000, color: "#9C27B0", icon: "🏆"},
        {id: 6, name: "Legend", minTotalXp: 50000, color: "#F96443", icon: "👑"},
    ],
    xpToNextLeague: 1130,
    nextLeagueId: 3,
};

export const notificationSeenMock: INotificationSeenResponse = {
    ok: true,
};
