import {makeAutoObservable, runInAction} from "mobx";
import {isAxiosError} from "axios";
import {apiService} from "@/shared/api";
import type {IError, ISortDictionaryOption, IWordItem} from "../helpers/types";
import type {RootStores} from "./stores";

export class DictionaryStore {
    rootStores: RootStores;
    public words: IWordItem[] | null = null;
    public isLoaded = false;
    public offset: number = 0;
    public LIMIT: number = 10;
    public sortBy: ISortDictionaryOption = "newest";
    public error: IError = null;
    public total: number | null = null;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false
        });
        this.getWords = this.getWords.bind(this);
        this.updateDictionaryWords = this.updateDictionaryWords.bind(this);
        this.changeSortBy = this.changeSortBy.bind(this);
        this.nextPage = this.nextPage.bind(this);
        this.deleteWord = this.deleteWord.bind(this);
        this.setOffset = this.setOffset.bind(this);
    }

    async getWords() {
        if (this.words) {
            return this.words;
        }
        return this.updateDictionaryWords();
    }
   setOffset(offset:number) {
        this.offset = offset;
    }
    async updateDictionaryWords(offset?: number, limit?: number) {
        const currentOffset = typeof offset === "undefined" ? this.offset: offset;
        const currentLimit = typeof limit === "undefined" ? this.LIMIT: limit;
        try {
            const data = await apiService.dictionary.getList(currentOffset, currentLimit, this.sortBy);
            runInAction(() => {
                this.words = data.dictionary;
                this.total = data.total;
                this.error = null;
                this.isLoaded = true;
            });
            void this.rootStores.studyStatusStore.getStatus();
            return data;
        } catch (e: unknown) {
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Dictionary: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "dictionary"
                }
                this.words = [];
                this.total = 0;
                this.rootStores.errorStore.addError(this.error);
                this.isLoaded = false;
            });
        }
    }
    async nextPage() {
        const prevOffset = this.offset;
        this.offset = (this.words || []).length || 0;

        try {
            const data = await apiService.dictionary.getList(this.offset, this.LIMIT, this.sortBy);
            runInAction(() => {
                const dictionary = data.dictionary;
                this.words = [...(this.words || []), ...dictionary];
                this.total = data.total;
                this.error = null;
            });
            return data;
        } catch (e: unknown) {
            this.offset = prevOffset;
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Dictionary: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "dictionary"
                };
                this.rootStores.errorStore.addError(this.error);
            });
            throw e;
        }
    }

    async deleteWord(wordId: number) {
        try {
            const data = await apiService.dictionary.deleteWord(wordId);
            runInAction(() => {
                this.total = data.total;
                this.error = null;
            });
        } catch (e: unknown) {
            runInAction(() => {
                this.error = {
                    status: isAxiosError(e) ? String(e.status) : void 0,
                    message: `Dictionary delete: ${isAxiosError(e) ? e.message : "Unknown error"}`,
                    errorType: "dictionary"
                }
                this.words = [];
                this.total = 0;
                this.rootStores.errorStore.addError(this.error);
                this.isLoaded = false;
            });
        }
    }

    changeSortBy(newSort: ISortDictionaryOption) {
        if (this.sortBy !== newSort){
            this.sortBy = newSort;
        }
    }
}