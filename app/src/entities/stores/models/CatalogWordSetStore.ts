import {makeAutoObservable, runInAction} from "mobx";
import {isAxiosError} from "axios";
import {catalogWordSetsApi} from "@/shared/api/catalogWordSets";
import type {
    Category,
    Difficulty,
    IPaginationInfo,
    ICatalogCreateWordSetRequest,
    ICatalogUpdateWordSetRequest,
    ICatalogWordSetDeleteResponse,
    ICatalogWordSetDetailsResponse,
    ICatalogWordSetResponse,
    ICatalogWordSetSummary,
} from "@/shared/api/catalogWordSets";
import type {RootStores} from "./stores";

interface IFilters {
    studyLanguage: string | null;
    nativeLanguage: string | null;
    difficulty: Difficulty[];
    category: Category[];
}

const ADMIN_PAGE_SIZE = 1000;

const DEFAULT_PAGINATION: IPaginationInfo = {
    page: 0,
    size: ADMIN_PAGE_SIZE,
    totalElements: 0,
    totalPages: 0,
    last: true,
};

const DEFAULT_FILTERS: IFilters = {
    studyLanguage: null,
    nativeLanguage: null,
    difficulty: [],
    category: [],
};

export class CatalogWordSetStore {
    rootStores: RootStores;
    public sets: ICatalogWordSetSummary[] = [];
    public pagination: IPaginationInfo = {...DEFAULT_PAGINATION};
    public filters: IFilters = {...DEFAULT_FILTERS};
    public current: ICatalogWordSetDetailsResponse | null = null;
    public loadingList = false;
    public loadingDetails = false;
    public saving = false;
    public deleting = false;

    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false,
        });
        this.fetchSets = this.fetchSets.bind(this);
        this.fetchSet = this.fetchSet.bind(this);
        this.createSet = this.createSet.bind(this);
        this.updateSet = this.updateSet.bind(this);
        this.deleteSet = this.deleteSet.bind(this);
        this.setFilter = this.setFilter.bind(this);
        this.resetFilters = this.resetFilters.bind(this);
        this.reset = this.reset.bind(this);
        this.resetCurrent = this.resetCurrent.bind(this);
    }

    async fetchSets() {
        this.loadingList = true;
        try {
            const data = await catalogWordSetsApi.getAllSets(0, ADMIN_PAGE_SIZE);
            runInAction(() => {
                this.sets = data.sets;
                this.pagination = data.pagination;
                this.loadingList = false;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async fetchSet(id: number) {
        this.loadingDetails = true;
        try {
            const data = await catalogWordSetsApi.getWordSet(id);
            runInAction(() => {
                this.current = data;
                this.loadingDetails = false;
            });
        } catch (e: unknown) {
            this.pushError(e);
        }
    }

    async createSet(req: ICatalogCreateWordSetRequest): Promise<ICatalogWordSetResponse | null> {
        this.saving = true;
        try {
            const data = await catalogWordSetsApi.createWordSet(req);
            runInAction(() => {
                this.saving = false;
            });
            return data;
        } catch (e: unknown) {
            this.pushError(e);
            return null;
        }
    }

    async updateSet(id: number, req: ICatalogUpdateWordSetRequest): Promise<ICatalogWordSetResponse | null> {
        this.saving = true;
        try {
            const data = await catalogWordSetsApi.updateWordSet(id, req);
            runInAction(() => {
                this.saving = false;
            });
            return data;
        } catch (e: unknown) {
            this.pushError(e);
            return null;
        }
    }

    async deleteSet(id: number): Promise<ICatalogWordSetDeleteResponse | null> {
        this.deleting = true;
        try {
            const data = await catalogWordSetsApi.deleteWordSet(id);
            runInAction(() => {
                if (data.ok) {
                    this.sets = this.sets.filter((s) => s.id !== id);
                    if (this.current?.id === id) {
                        this.current = null;
                    }
                }
                this.deleting = false;
            });
            return data;
        } catch (e: unknown) {
            this.pushError(e);
            return null;
        }
    }

    setFilter(patch: Partial<IFilters>) {
        this.filters = {...this.filters, ...patch};
    }

    resetFilters() {
        this.filters = {...DEFAULT_FILTERS};
    }

    reset() {
        this.sets = [];
        this.pagination = {...DEFAULT_PAGINATION};
        this.filters = {...DEFAULT_FILTERS};
        this.current = null;
        this.loadingList = false;
        this.loadingDetails = false;
        this.saving = false;
        this.deleting = false;
    }

    resetCurrent() {
        this.current = null;
        this.loadingDetails = false;
    }

    get filteredSets(): ICatalogWordSetSummary[] {
        return this.sets.filter((s) => {
            if (this.filters.studyLanguage !== null && s.studyLanguage !== this.filters.studyLanguage) return false;
            if (this.filters.nativeLanguage !== null && s.nativeLanguage !== this.filters.nativeLanguage) return false;
            if (this.filters.difficulty.length > 0 && !this.filters.difficulty.includes(s.difficulty)) return false;
            if (this.filters.category.length > 0 && !this.filters.category.includes(s.category)) return false;
            return true;
        });
    }

    get totalCount(): number {
        return this.pagination.totalElements;
    }

    private pushError(e: unknown) {
        runInAction(() => {
            this.loadingList = false;
            this.loadingDetails = false;
            this.saving = false;
            this.deleting = false;
            const message = isAxiosError(e) ? e.message : "Unknown error";
            const status = isAxiosError(e) ? String(e.status) : void 0;
            this.rootStores.errorStore.addError({
                status,
                message: `Catalog: ${message}`,
                errorType: "catalog",
            });
        });
    }
}
