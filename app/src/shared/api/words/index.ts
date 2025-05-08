import type {AxiosInstance} from "axios";
import {withMock} from "@/shared/api/utils";
import type {IWorldSearch} from "@/entities/stores";
import {searchWords} from "./mock";

export class WordsService {
    private axiosClassic: AxiosInstance;
    private readonly isMock: boolean;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
    }

    async search(query: string): Promise<IWorldSearch | undefined> {
        return withMock<IWorldSearch>(
            () => this.axiosClassic.get<IWorldSearch>(`/words/search?query=${query}`),
            {
                isMock: this.isMock,
                mockData: searchWords(query)
            }
        );
    }
    async addStudy(query: string): Promise<object>  {
        return withMock<object>(
            () => this.axiosClassic.post(`/words/add-study?query=${query}`, {state: "study"}),
            {
                isMock: this.isMock,
                mockData: {}
            }
        );
    }
    async addTranslate(query: string, translation: string): Promise<object>  {
        return withMock<object>(
            () => this.axiosClassic.post(`/words/add-translate?query=${query}&translation=${translation}`),
            {
                isMock: this.isMock,
                mockData: {}
            }
        );
    }
    
}