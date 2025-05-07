import {makeAutoObservable, runInAction} from "mobx";
import type {IStudyScreen} from "@/entities/stores";
import type {RootStores} from "./stores";

export class StudyStore {
    rootStores: RootStores;
    public screen: IStudyScreen | null = null;
    public isLoaded = false;
    public error: string | null = null;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false
        });
    }
}