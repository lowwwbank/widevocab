import axios from "axios";
import type {CreateAxiosDefaults} from "axios";
import {withMock} from "../utils";
import type {
    ILeaderboard,
    ILeagues,
    IMyCard,
    INotificationSeenResponse,
} from "./types";
import {
    leaderboardMock,
    leaguesMock,
    myCardMock,
    notificationSeenMock,
} from "./mocks";

const USE_MOCKS = false;

const axiosClassic = axios.create({
    baseURL: "/api",
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
    },
} as CreateAxiosDefaults);

export const leaderboardApi = {
    async getLeaderboard() {
        return withMock(
            () => axiosClassic.get<ILeaderboard>("/leaderboard"),
            {isMock: USE_MOCKS, mockData: leaderboardMock},
        );
    },
    async getMyCard() {
        return withMock(
            () => axiosClassic.get<IMyCard>("/leaderboard/me"),
            {isMock: USE_MOCKS, mockData: myCardMock},
        );
    },
    async markNotificationSeen() {
        return withMock(
            () => axiosClassic.post<INotificationSeenResponse>("/leaderboard/notification/seen"),
            {isMock: USE_MOCKS, mockData: notificationSeenMock},
        );
    },
    async getLeagues() {
        return withMock(
            () => axiosClassic.get<ILeagues>("/leagues"),
            {isMock: USE_MOCKS, mockData: leaguesMock},
        );
    },
};

export type * from "./types";
