import {makeAutoObservable} from "mobx";
import type {RootStore} from "./store.ts";
import {apiService} from "@/shared/api";

export class TranslationStore {
    rootStore: RootStore;
    translation: Record<string, string> | undefined;
    constructor(rootStore: RootStore) {
        this.rootStore = rootStore;
        makeAutoObservable(this, {
            rootStore: false
        });
    }

    async getTranslation(lang: string) {
        try {
            this.translation = await apiService.translate.getTranslate(lang)
        } catch (e){
            console.error("getTranslation", e)
        } finally {

        }

    }
}