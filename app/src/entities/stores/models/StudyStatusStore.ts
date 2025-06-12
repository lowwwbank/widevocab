import {makeAutoObservable, runInAction} from "mobx";
import {apiService} from "@/shared/api";
import type {IError, IStudyStatus} from "../helpers/types";
import type {RootStores} from "./stores";
import {isAxiosError} from "axios";

export class StudyStatusStore {
    rootStores: RootStores;
    public status?: IStudyStatus;
    public isLoaded = false;
    public error: IError = null;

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
        } catch (e: unknown) {
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Study status: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "study-status"
                }
                this.rootStores.errorStore.addError(this.error);
                this.isLoaded = false;
            });
        }
    }
}