import axios from "axios";
import type {CreateAxiosDefaults} from "axios";
import {withMock} from "../utils";
import {buildMockPage, MOCK_DETAILS} from "./mocks";
import type {
    IGetSetsParams,
    IWordSetAddResponse,
    IWordSetDetails,
    IWordSetListResponse,
    IWordSetRemoveResponse,
} from "./types";

const IS_MOCK = true;

const axiosClassic = axios.create({
    baseURL: "/api",
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
    },
} as CreateAxiosDefaults);

export const wordSetsApi = {
    getSets(params?: IGetSetsParams) {
        return withMock(
            () => axiosClassic.get<IWordSetListResponse>("/word-sets", {params}),
            {isMock: IS_MOCK, mockData: buildMockPage(params)}
        );
    },
    getDetails(id: number) {
        return withMock(
            () => axiosClassic.get<IWordSetDetails>(`/word-sets/${id}`),
            {isMock: IS_MOCK, mockData: MOCK_DETAILS[id]}
        );
    },
    addSet(id: number) {
        return withMock(
            () => axiosClassic.post<IWordSetAddResponse>(`/word-sets/${id}/add`),
            {
                isMock: IS_MOCK,
                mockData: {ok: true, addedCount: 95, skippedDuplicates: 5},
            }
        );
    },
    removeSet(id: number) {
        return withMock(
            () => axiosClassic.delete<IWordSetRemoveResponse>(`/word-sets/${id}/remove`),
            {isMock: IS_MOCK, mockData: {ok: true, removedCount: 95}}
        );
    },
};

export type * from "./types";
