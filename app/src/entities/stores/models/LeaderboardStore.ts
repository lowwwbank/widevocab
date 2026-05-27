import {makeAutoObservable, runInAction} from "mobx";
import {isAxiosError} from "axios";
import {leaderboardApi} from "@/shared/api/leaderboard";
import type {ILeaderboard, ILeagues, IMyCard} from "@/shared/api/leaderboard";
import type {RootStores} from "./stores";

export class LeaderboardStore {
    rootStores: RootStores;
    public leaderboard: ILeaderboard | null = null;
    public miniCard: IMyCard | null = null;
    public leagues: ILeagues | null = null;
    public loading = false;

    private leaderboardRequestId = 0;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false,
        });
        this.fetchLeaderboard = this.fetchLeaderboard.bind(this);
        this.fetchMiniCard = this.fetchMiniCard.bind(this);
        this.fetchLeagues = this.fetchLeagues.bind(this);
        this.markNotificationSeen = this.markNotificationSeen.bind(this);
        this.reset = this.reset.bind(this);
    }

    async fetchLeaderboard(leagueId?: number) {
        const requestId = ++this.leaderboardRequestId;
        this.loading = true;
        try {
            const data = await leaderboardApi.getLeaderboard(leagueId);
            runInAction(() => {
                if (requestId !== this.leaderboardRequestId) return;
                this.leaderboard = data;
                this.loading = false;
            });
        } catch (e: unknown) {
            if (requestId !== this.leaderboardRequestId) return;
            this.pushError(e);
        }
    }

    async fetchMiniCard() {
        try {
            const data = await leaderboardApi.getMyCard();
            runInAction(() => {
                this.miniCard = data;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async fetchLeagues() {
        try {
            const data = await leaderboardApi.getLeagues();
            runInAction(() => {
                this.leagues = data;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async markNotificationSeen() {
        try {
            const data = await leaderboardApi.markNotificationSeen();
            if (!data.ok) return;
            runInAction(() => {
                if (this.miniCard) {
                    this.miniCard = {
                        ...this.miniCard,
                        pendingLeagueNotification: null,
                    };
                }
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    reset() {
        this.leaderboard = null;
        this.miniCard = null;
        this.leagues = null;
        this.loading = false;
    }

    private pushError(e: unknown) {
        runInAction(() => {
            this.loading = false;
            const message = isAxiosError(e) ? e.message : "Unknown error";
            const status = isAxiosError(e) ? String(e.status) : void 0;
            this.rootStores.errorStore.addError({
                status,
                message: `Leaderboard: ${message}`,
                errorType: "leaderboard",
            });
        });
    }
}
