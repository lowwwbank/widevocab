import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {IStudyScreen} from "@/entities/stores";
import type {RootStores} from "./stores";

export class StudyRepeatStore {
    rootStores: RootStores;
    public screen: IStudyScreen | null = null;
    public isLoaded = false;
    public error: string | null = null;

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
        this.isLoaded = false;
        try {
            const data = await apiService.studyRepeatService.getNextScreen();
            runInAction(() => {
                this.screen = data;
                this.error = null;
                this.isLoaded = true;
            });
            console.log("Study newScreen", {data})
            return data;
        } catch (e){
            runInAction(() => {
                this.error = "Failed to load translation";
                this.screen = null;
                this.isLoaded = false;
            });
        }

    }
}