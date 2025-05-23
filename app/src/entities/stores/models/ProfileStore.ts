import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {IUserProfile} from "../helpers/types";
import type {RootStores} from "./stores";

export class ProfileStore {
    rootStores: RootStores;
    public profile: IUserProfile | null = null;
    public isLoaded = false;
    public error: string | null = null;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false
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
            return data
        } catch (e) {
            runInAction(() => {
                this.error = "Error getting profile";
                this.isLoaded = false;
            });
        }
    }
}