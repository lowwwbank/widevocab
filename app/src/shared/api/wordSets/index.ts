import axios from "axios";
import type {CreateAxiosDefaults} from "axios";
import type {
    IGetSetsParams,
    IWordSetAddResponse,
    IWordSetDetails,
    IWordSetListResponse,
    IWordSetRemoveResponse,
} from "./types";

const axiosClassic = axios.create({
    baseURL: "/api",
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
    },
    paramsSerializer: {indexes: null},
} as CreateAxiosDefaults);

export const wordSetsApi = {
    async getSets(params?: IGetSetsParams) {
        return (await axiosClassic.get<IWordSetListResponse>("/word-sets", {params})).data;
    },
    async getDetails(id: number) {
        return (await axiosClassic.get<IWordSetDetails>(`/word-sets/${id}`)).data;
    },
    async addSet(id: number) {
        return (await axiosClassic.post<IWordSetAddResponse>(`/word-sets/${id}/add`)).data;
    },
    async removeSet(id: number) {
        return (await axiosClassic.delete<IWordSetRemoveResponse>(`/word-sets/${id}/remove`)).data;
    },
};

export type * from "./types";
