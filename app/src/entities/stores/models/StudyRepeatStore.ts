import {isAxiosError} from "axios";
import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {IError, IStudyScreen} from "@/entities/stores";
import type {RootStores} from "./stores";

export class StudyRepeatStore {
    rootStores: RootStores;
    public screen: IStudyScreen | null = null;
    public isLoaded = false;
    public error: IError = null;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false
        });
        this.getScreen = this.getScreen.bind(this);
        this.newScreen = this.newScreen.bind(this);
        this.forgetScreen = this.forgetScreen.bind(this);
    }

    async getScreen() {
        return (
            (this.screen)
                ? this.screen
                : this.newScreen()
        );
    }
    forgetScreen() {
        this.screen = null;
    }
    async newScreen() {
        this.isLoaded = false;
        try {
            const data = await apiService.studyRepeat.getNextScreen();
            runInAction(() => {
                this.screen = data;
                this.error = null;
                this.isLoaded = true;
            });
            return data;
        } catch (e: unknown){
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Study repeat: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "study-repeat"
                }
                this.rootStores.errorStore.addError(this.error);
                this.isLoaded = false;
            });
        }

    }
}