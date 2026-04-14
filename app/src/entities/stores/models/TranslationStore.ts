import {isAxiosError} from "axios";
import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {RootStores} from "./stores";
import type {IError} from "@/entities/stores";

export class TranslationStore {
    rootStores: RootStores;
    public translation: Record<string, string> = {};
    public currentLang: string | null = null;
    public isLoaded = false;
    public error: IError = null;

    constructor(rootStore: RootStores) {
        this.rootStores = rootStore;
        makeAutoObservable(this, {
            rootStores: false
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
        this.error = null;
        try {
            await apiService.profile.editProfile({
                selectLang: lang
            });
        } catch (e: unknown) {
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Translation: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "translation"
                }
                this.rootStores.errorStore.addError(this.error);
                this.isLoaded = false;
            });
        }
    }

    async changeLang(lang: string) {
        const isInitialLoad = this.currentLang === null;
        if (isInitialLoad) {
            this.isLoaded = false;
        }
        try {
            const data = await apiService.translate.getTranslate(lang);
            runInAction(() => {
                if (data) {
                    this.translation = data;
                    this.currentLang = lang;
                    this.error = null;
                    this.isLoaded = true;
                } else {
                    throw new Error("Translation: data not found")
                }
            });
        } catch (e: unknown) {
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Translation: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "translation"           
                }
                this.rootStores.errorStore.addError(this.error);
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