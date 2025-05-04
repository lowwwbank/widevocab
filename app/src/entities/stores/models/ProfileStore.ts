import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {IUserProfile} from "../helpers/types";
import type {RootStore} from "./store.ts";

export class ProfileStore {
    rootStore: RootStore;
    public profile: IUserProfile | null = null;
    public isLoaded = false;
    public error: string | null = null;

    constructor(rootStore: RootStore) {
        this.rootStore = rootStore;
        makeAutoObservable(this, {
            rootStore: false
        });
        this.getProfile = this.getProfile.bind(this);
    }

    async getProfile() {
        if (this.profile) {
            return this.profile;
        }
        try {
            const data = await apiService.profile.getProfile();
            runInAction(() => {
                this.profile = data;
                this.error = null;
                this.isLoaded = true;
            });
        } catch (e) {
            runInAction(() => {
                this.error = "Error getting profile";
                this.isLoaded = false;
            });
        }
    }
}