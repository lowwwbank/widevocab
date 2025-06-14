import {makeAutoObservable, runInAction} from "mobx";
import {isAxiosError} from "axios";
import {apiService} from "@/shared/api";
import type {IError, IUserProfile} from "../helpers/types";
import type {RootStores} from "./stores";

export class ProfileStore {
    rootStores: RootStores;
    public profile: IUserProfile | null = null;
    public isLoaded = false;
    public error: IError = null;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false
        });
        this.getProfile = this.getProfile.bind(this);
        this.newProfile = this.newProfile.bind(this);
    }
    async getProfile() {
        if (this.profile) {
            return this.profile;
        }
        return this.newProfile();

    }
    async newProfile() {
        try {
            const data = await apiService.profile.getProfile();
            runInAction(() => {
                this.profile = data;
                this.error = null;
                this.isLoaded = true;
            });
            return data
        } catch (e: unknown) {
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Profile: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "profile"
                }
                this.rootStores.errorStore.addError(this.error);
                this.isLoaded = false;
            });
        }
    }
}