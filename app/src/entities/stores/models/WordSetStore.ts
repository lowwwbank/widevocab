import {makeAutoObservable, runInAction} from "mobx";
import {isAxiosError} from "axios";
import {wordSetsApi} from "@/shared/api/wordSets";
import type {
    Difficulty,
    IPaginationInfo,
    IWordSetDetails,
    IWordSetSummary,
} from "@/shared/api/wordSets";
import type {RootStores} from "./stores";

interface IFilters {
    difficulty: Difficulty[];
    category: string[];
}

interface IAddResult {
    addedCount: number;
    skippedDuplicates: number;
}

const DEFAULT_PAGE_SIZE = 20;
const PREVIEW_SIZE = 10;

const DEFAULT_PAGINATION: IPaginationInfo = {
    page: 0,
    size: DEFAULT_PAGE_SIZE,
    totalElements: 0,
    totalPages: 0,
    last: true,
};

export class WordSetStore {
    rootStores: RootStores;
    public sets: IWordSetSummary[] = [];
    public previewSets: IWordSetSummary[] = [];
    public pagination: IPaginationInfo = {...DEFAULT_PAGINATION};
    public filters: IFilters = {difficulty: [], category: []};
    public selectedSet: IWordSetDetails | null = null;
    public loading = false;
    public addResult: IAddResult | null = null;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false,
        });
        this.fetchSets = this.fetchSets.bind(this);
        this.loadMore = this.loadMore.bind(this);
        this.setFilter = this.setFilter.bind(this);
        this.fetchPreviewSets = this.fetchPreviewSets.bind(this);
        this.fetchDetails = this.fetchDetails.bind(this);
        this.addSet = this.addSet.bind(this);
        this.removeSet = this.removeSet.bind(this);
        this.resetSelectedSet = this.resetSelectedSet.bind(this);
        this.resetAddResult = this.resetAddResult.bind(this);
        this.resetCatalog = this.resetCatalog.bind(this);
        this.reset = this.reset.bind(this);
    }

    async fetchSets() {
        this.loading = true;
        try {
            const data = await wordSetsApi.getSets({
                ...this.filters,
                page: 0,
                size: this.pagination.size,
            });
            runInAction(() => {
                this.sets = data.sets;
                this.pagination = data.pagination;
                this.loading = false;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async loadMore() {
        if (this.pagination.last || this.loading) return;
        this.loading = true;
        try {
            const nextPage = this.pagination.page + 1;
            const data = await wordSetsApi.getSets({
                ...this.filters,
                page: nextPage,
                size: this.pagination.size,
            });
            runInAction(() => {
                this.sets = [...this.sets, ...data.sets];
                this.pagination = data.pagination;
                this.loading = false;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async setFilter(next: IFilters) {
        this.filters = next;
        this.sets = [];
        this.pagination = {...DEFAULT_PAGINATION, size: this.pagination.size};
        await this.fetchSets();
    }

    async fetchPreviewSets() {
        try {
            const data = await wordSetsApi.getSets({page: 0, size: PREVIEW_SIZE});
            runInAction(() => {
                this.previewSets = data.sets;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async fetchDetails(id: number) {
        this.loading = true;
        try {
            const data = await wordSetsApi.getDetails(id);
            runInAction(() => {
                this.selectedSet = data;
                this.loading = false;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async addSet(id: number) {
        try {
            const data = await wordSetsApi.addSet(id);
            runInAction(() => {
                this.addResult = {
                    addedCount: data.addedCount,
                    skippedDuplicates: data.skippedDuplicates,
                };
                this.syncIsAdded(id, true);
                this.syncWordsInSelected(id, true);
            });
            await this.rootStores.dictionaryStore.updateDictionaryWords();
            await this.rootStores.studyStatusStore.getStatus();
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async removeSet(id: number) {
        try {
            const data = await wordSetsApi.removeSet(id);
            if (!data.ok) return;
            runInAction(() => {
                this.syncIsAdded(id, false);
                this.syncWordsInSelected(id, false);
                this.addResult = null;
            });
            if (this.selectedSet?.id === id) {
                const fresh = await wordSetsApi.getDetails(id);
                runInAction(() => {
                    this.selectedSet = fresh;
                });
            }
            await this.rootStores.dictionaryStore.updateDictionaryWords();
            await this.rootStores.studyStatusStore.getStatus();
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    resetSelectedSet() {
        this.selectedSet = null;
        this.addResult = null;
    }

    resetAddResult() {
        this.addResult = null;
    }

    resetCatalog() {
        this.sets = [];
        this.selectedSet = null;
        this.addResult = null;
        this.pagination = {...DEFAULT_PAGINATION};
        this.filters = {difficulty: [], category: []};
    }

    reset() {
        this.sets = [];
        this.previewSets = [];
        this.selectedSet = null;
        this.addResult = null;
        this.pagination = {...DEFAULT_PAGINATION};
        this.filters = {difficulty: [], category: []};
    }

    private syncIsAdded(id: number, isAdded: boolean) {
        this.sets = this.sets.map((s) => (s.id === id ? {...s, isAdded} : s));
        this.previewSets = this.previewSets.map((s) =>
            s.id === id ? {...s, isAdded} : s
        );
        if (this.selectedSet && this.selectedSet.id === id) {
            this.selectedSet = {...this.selectedSet, isAdded};
        }
    }

    private syncWordsInSelected(id: number, isInDictionary: boolean) {
        if (!this.selectedSet || this.selectedSet.id !== id) return;
        this.selectedSet = {
            ...this.selectedSet,
            words: this.selectedSet.words.map((w) => ({...w, isInDictionary})),
        };
    }

    private pushError(e: unknown) {
        runInAction(() => {
            this.loading = false;
            const message = isAxiosError(e) ? e.message : "Unknown error";
            const status = isAxiosError(e) ? String(e.status) : void 0;
            this.rootStores.errorStore.addError({
                status,
                message: `Word Sets: ${message}`,
                errorType: "word-sets",
            });
        });
    }
}
