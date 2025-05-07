import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {RootStores} from "./stores";

export class TranslationStore {
    rootStore: RootStores;
    public translation: Record<string, string> = {};
    public currentLang: string | null = null;
    public isLoaded = false;
    public error: string | null = null;

    constructor(rootStore: RootStores) {
        this.rootStore = rootStore;
        makeAutoObservable(this, {
            rootStore: false
        });
        this.setLang = this.setLang.bind(this);
        this.getTranslation = this.getTranslation.bind(this);
        this.changeLang = this.changeLang.bind(this);
        this.editLang = this.editLang.bind(this);
    }

    async setLang(lang: string) {
        if (this.currentLang === lang) return;
        await this.changeLang(lang);
    }

    async editLang(lang: string) {
        await apiService.profile.editProfile({
            selectedLang: lang
        });
    }

    async changeLang(lang: string) {
        this.isLoaded = false;
        try {
            const data = await apiService.translate.getTranslate(lang);
            runInAction(() => {
                if (data) {
                    this.translation = data;
                    this.currentLang = lang;
                    this.error = null;
                    this.isLoaded = true;
                } else {
                    this.error = "Failed to load translation";
                    this.currentLang = null;
                    this.isLoaded = false;
                }
            });
        } catch (error) {
            runInAction(() => {
                this.error = "Failed to load translation";
                this.currentLang = null;
                this.isLoaded = false;
            });
        }
    }

    getTranslation(lang?: string) {
        return ((!lang)
                ? this.translation
                : (this.currentLang === lang)
                    ? this.translation
                    : null
        );
    }
}