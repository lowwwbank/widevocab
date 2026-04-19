export type Difficulty = "BEGINNER" | "INTERMEDIATE" | "ADVANCED";

export interface IWordSetSummary {
    id: number;
    name: string;
    shortDescription: string;
    difficulty: Difficulty;
    category: string;
    wordCount: number;
    imageUrl: string | null;
    isAdded: boolean;
}

export interface IPaginationInfo {
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}

export interface IWordSetListResponse {
    sets: IWordSetSummary[];
    pagination: IPaginationInfo;
}

export interface IWordSetItem {
    studyLangWord: string;
    userLangWord: string;
    isInDictionary: boolean;
}

export interface IWordSetDetails {
    id: number;
    name: string;
    shortDescription: string;
    fullDescription: string | null;
    difficulty: Difficulty;
    category: string;
    wordCount: number;
    imageUrl: string | null;
    isAdded: boolean;
    words: IWordSetItem[];
}

export interface IWordSetAddResponse {
    ok: boolean;
    addedCount: number;
    skippedDuplicates: number;
}

export interface IWordSetRemoveResponse {
    ok: boolean;
    removedCount: number;
}

export interface IGetSetsParams {
    difficulty?: Difficulty[];
    category?: string[];
    page?: number;
    size?: number;
}
