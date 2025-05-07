import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {IStudyStatus} from "../helpers/types";
import type {RootStores} from "./stores";

export class StudyStatusStore {
    rootStores: RootStores;
    public status?: IStudyStatus;
    public isLoaded = false;
    public error: string | null = null;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false
        });
        this.getStatus = this.getStatus.bind(this);
        this.initStatus = this.initStatus.bind(this);
    }
    async initStatus() {
        if (this.status) {
            return this.status;
        }
        await this.getStatus();
    }

    async getStatus() {
        try {
            const data = await apiService.studyStatus.getStudyStatus();
            runInAction(() => {
                this.status = data;
                this.error = null;
                this.isLoaded = true;
            });
        } catch (e) {
            runInAction(() => {
                this.error = "Error getting study status";
                this.isLoaded = false;
            });
        }
    }
}