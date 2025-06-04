import {isAxiosError} from "axios";
import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {IError, IStudyScreen} from "@/entities/stores";
import type {RootStores} from "./stores";

export class StudyStore {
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
    }
    async getScreen() {
        return (
            (this.screen)
                ? this.screen
                : this.newScreen()
        );
    }

    async newScreen() {
        console.log("newScreen")
        this.isLoaded = false;
        try {
            const data = await apiService.studyService.getNextScreen();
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
                    message: `Study: ${isAxiosError(e) ? e.message : 'Unknown error'}`,
                    errorType: "study"                    
                }
                this.rootStores.errorStore.addError(this.error);
                this.isLoaded = false;
            });
        }
    }
}