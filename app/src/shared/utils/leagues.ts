export type LeagueKey = "bronze" | "silver" | "gold" | "platinum" | "master" | "legend";

export interface LeagueMeta {
    key: LeagueKey;
    name: string;
    color: string;
    gradient: string;
    icon: string;
    minTotalXp: number;
}

export const LEAGUES: Record<number, LeagueMeta> = {
    1: {
        key: "bronze",
        name: "Bronze",
        color: "#CD7F32",
        gradient: "linear-gradient(135deg, #CD7F32, #8B4513)",
        icon: "🥉",
        minTotalXp: 0,
    },
    2: {
        key: "silver",
        name: "Silver",
        color: "#C0C0C0",
        gradient: "linear-gradient(135deg, #C0C0C0, #888888)",
        icon: "🥈",
        minTotalXp: 500,
    },
    3: {
        key: "gold",
        name: "Gold",
        color: "#FFD700",
        gradient: "linear-gradient(135deg, #FFD700, #B8860B)",
        icon: "🥇",
        minTotalXp: 2000,
    },
    4: {
        key: "platinum",
        name: "Platinum",
        color: "#5EC4DC",
        gradient: "linear-gradient(135deg, #5EC4DC, #2F7A8C)",
        icon: "🔷",
        minTotalXp: 5000,
    },
    5: {
        key: "master",
        name: "Master",
        color: "#9C27B0",
        gradient: "linear-gradient(135deg, #9C27B0, #5B1773)",
        icon: "🏆",
        minTotalXp: 25000,
    },
    6: {
        key: "legend",
        name: "Legend",
        color: "#F96443",
        gradient: "linear-gradient(135deg, #F96443, #FFD700)",
        icon: "👑",
        minTotalXp: 50000,
    },
};

const FALLBACK_LEAGUE = LEAGUES[1];

export const getLeague = (id: number | null | undefined): LeagueMeta =>
    id != null && LEAGUES[id] ? LEAGUES[id] : FALLBACK_LEAGUE;

export const LEAGUE_ACCENT_RGBA: Record<number, string> = {
    1: "rgba(205,127,50,0.22)",
    2: "rgba(192,192,192,0.22)",
    3: "rgba(255,215,0,0.22)",
    4: "rgba(94,196,220,0.22)",
    5: "rgba(156,39,176,0.22)",
    6: "rgba(249,100,67,0.22)",
};

export const getLeagueAccentRgba = (id: number | null | undefined): string =>
    id != null && LEAGUE_ACCENT_RGBA[id] ? LEAGUE_ACCENT_RGBA[id] : LEAGUE_ACCENT_RGBA[1];

export const hexToRgba = (hex: string, alpha: number): string => {
    const h = hex.replace("#", "");
    const r = parseInt(h.slice(0, 2), 16);
    const g = parseInt(h.slice(2, 4), 16);
    const b = parseInt(h.slice(4, 6), 16);
    return `rgba(${r},${g},${b},${alpha})`;
};
