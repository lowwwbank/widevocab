import {apiClient} from "../client";
import type {
    ICatalogCreateWordSetRequest,
    ICatalogUpdateWordSetRequest,
    ICatalogWordSetDeleteResponse,
    ICatalogWordSetDetailsResponse,
    ICatalogWordSetListResponse,
    ICatalogWordSetResponse,
} from "./types";

export const catalogWordSetsApi = {
    async getAllSets(page = 0, size = 1000): Promise<ICatalogWordSetListResponse> {
        return (await apiClient.get<ICatalogWordSetListResponse>("/catalog/word-sets", {
            params: {page, size},
        })).data;
    },
    async getWordSet(id: number): Promise<ICatalogWordSetDetailsResponse> {
        return (await apiClient.get<ICatalogWordSetDetailsResponse>(`/catalog/word-sets/${id}`)).data;
    },
    async createWordSet(req: ICatalogCreateWordSetRequest): Promise<ICatalogWordSetResponse> {
        return (await apiClient.post<ICatalogWordSetResponse>("/catalog/word-sets", req)).data;
    },
    async updateWordSet(id: number, req: ICatalogUpdateWordSetRequest): Promise<ICatalogWordSetResponse> {
        return (await apiClient.put<ICatalogWordSetResponse>(`/catalog/word-sets/${id}`, req)).data;
    },
    async deleteWordSet(id: number): Promise<ICatalogWordSetDeleteResponse> {
        return (await apiClient.delete<ICatalogWordSetDeleteResponse>(`/catalog/word-sets/${id}`)).data;
    },
};

export type * from "./types";
