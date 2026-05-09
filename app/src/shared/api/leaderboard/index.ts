import {apiClient} from "../client";
import type {
    ILeaderboard,
    ILeagues,
    IMyCard,
    INotificationSeenResponse,
} from "./types";

export const leaderboardApi = {
    async getLeaderboard(leagueId?: number) {
        return (await apiClient.get<ILeaderboard>("/leaderboard", {
            params: leagueId !== undefined ? {leagueId} : undefined,
        })).data;
    },
    async getMyCard() {
        return (await apiClient.get<IMyCard>("/leaderboard/me")).data;
    },
    async markNotificationSeen() {
        return (await apiClient.post<INotificationSeenResponse>("/leaderboard/notification/seen")).data;
    },
    async getLeagues() {
        return (await apiClient.get<ILeagues>("/leagues")).data;
    },
};

export type * from "./types";
