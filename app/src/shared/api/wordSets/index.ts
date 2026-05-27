import {apiClient} from "../client";
import type {
    IGetSetsParams,
    IWordSetAddResponse,
    IWordSetDetails,
    IWordSetListResponse,
    IWordSetRemoveResponse,
    IWordSetTranslateRequest,
    IWordSetTranslateResponse,
} from "./types";

export const wordSetsApi = {
    async getSets(params?: IGetSetsParams) {
        return (await apiClient.get<IWordSetListResponse>("/word-sets", {
            params,
            paramsSerializer: {indexes: null},
        })).data;
    },
    async getDetails(id: number) {
        return (await apiClient.get<IWordSetDetails>(`/word-sets/${id}`)).data;
    },
    async addSet(id: number) {
        return (await apiClient.post<IWordSetAddResponse>(`/word-sets/${id}/add`)).data;
    },
    async removeSet(id: number) {
        return (await apiClient.delete<IWordSetRemoveResponse>(`/word-sets/${id}/remove`)).data;
    },
    async translate(req: IWordSetTranslateRequest) {
        return (await apiClient.post<IWordSetTranslateResponse>("/word-sets/translate", req)).data;
    },
};

export type * from "./types";
