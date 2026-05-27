import type {Category, Difficulty, IPaginationInfo} from "../types";

export type {Category, Difficulty, IPaginationInfo};

export interface ICatalogWordSetSummary {
    id: number;
    name: string;
    shortDescription?: string;
    studyLanguage: string;
    nativeLanguage: string;
    difficulty: Difficulty;
    category: Category;
    wordCount: number;
    imageUrl: string | null;
    ownerId: number | null;
    usersCount: number;
    createdAt: string;
}

export interface ICatalogWordSetListResponse {
    sets: ICatalogWordSetSummary[];
    pagination: IPaginationInfo;
}

export interface IWordItemResponse {
    studyLangWord: string;
    userLangWord: string;
    position: number;
}

export interface ICatalogWordSetDetailsResponse {
    id: number;
    name: string;
    shortDescription: string;
    fullDescription: string | null;
    studyLanguage: string;
    nativeLanguage: string;
    difficulty: Difficulty;
    category: Category;
    imageUrl: string | null;
    wordCount: number;
    usersCount: number;
    ownerId: number | null;
    createdAt: string;
    words: IWordItemResponse[];
}

export interface IWordItemRequest {
    studyLangWord: string;
    userLangWord: string;
}

export interface ICatalogCreateWordSetRequest {
    name: string;
    shortDescription: string;
    fullDescription?: string | null;
    studyLanguage: string;
    nativeLanguage: string;
    difficulty: Difficulty;
    category: Category;
    imageUrl?: string | null;
    words: IWordItemRequest[];
}

export interface ICatalogUpdateWordSetRequest {
    name?: string;
    shortDescription?: string;
    fullDescription?: string | null;
    difficulty?: Difficulty;
    category?: Category;
    imageUrl?: string | null;
    words?: IWordItemRequest[];
}

export interface ICatalogWordSetResponse {
    id: number;
    name: string;
    studyLanguage: string;
    nativeLanguage: string;
    wordCount: number;
    createdAt: string;
}

export interface ICatalogWordSetDeleteResponse {
    ok: boolean;
    affectedUsers: number;
}
