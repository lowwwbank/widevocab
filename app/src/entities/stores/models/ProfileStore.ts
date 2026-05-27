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
        this.changeStudyLanguage = this.changeStudyLanguage.bind(this);
        this.changeNativeLanguage = this.changeNativeLanguage.bind(this);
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
            void this.rootStores.leaderboardStore.fetchMiniCard();
            return data
        } catch (e: unknown) {
            runInAction(() => {
                const status = isAxiosError(e) ? String(e.status) : void 0;
                this.error = {
                    status,
                    message: `Profile: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "profile"
                }
                // 401/403 = expected "not authenticated" state — auth guard handles navigation
                if (status !== "401" && status !== "403") {
                    this.rootStores.errorStore.addError(this.error);
                }
                this.isLoaded = false;
            });
        }
    }
    async changeStudyLanguage(studyLanguage: string) {
        try {
            await apiService.profile.changeStudyLanguage(studyLanguage);
            await this.newProfile();
            this.rootStores.dictionaryStore.setOffset(0);
            await this.rootStores.dictionaryStore.updateDictionaryWords(0);
            await this.rootStores.studyStatusStore.getStatus();
            const hadCatalogData = this.rootStores.wordSetStore.sets.length > 0;
            this.rootStores.wordSetStore.reset();
            await this.rootStores.wordSetStore.fetchPreviewSets();
            if (hadCatalogData) {
                await this.rootStores.wordSetStore.fetchSets();
            }
        } catch (e: unknown) {
            runInAction(() => {
                const status = isAxiosError(e) ? String(e.status) : void 0;
                this.error = {
                    status,
                    message: `Profile: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "profile"
                }
                this.rootStores.errorStore.addError(this.error);
            });
        }
    }

    async changeNativeLanguage(nativeLanguage: string) {
        try {
            const previousStudyLanguage = this.profile?.studyLanguage;
            await apiService.profile.changeNativeLanguage(nativeLanguage);
            await this.newProfile();
            await this.rootStores.translationStore.changeLang(nativeLanguage);
            const studySwapped = previousStudyLanguage !== undefined
                && this.profile?.studyLanguage !== previousStudyLanguage;
            if (studySwapped) {
                this.rootStores.dictionaryStore.setOffset(0);
                await this.rootStores.dictionaryStore.updateDictionaryWords(0);
                await this.rootStores.studyStatusStore.getStatus();
                const hadCatalogData = this.rootStores.wordSetStore.sets.length > 0;
                this.rootStores.wordSetStore.reset();
                await this.rootStores.wordSetStore.fetchPreviewSets();
                if (hadCatalogData) {
                    await this.rootStores.wordSetStore.fetchSets();
                }
            }
        } catch (e: unknown) {
            runInAction(() => {
                const status = isAxiosError(e) ? String(e.status) : void 0;
                this.error = {
                    status,
                    message: `Profile: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "profile"
                }
                this.rootStores.errorStore.addError(this.error);
            });
        }
    }
}