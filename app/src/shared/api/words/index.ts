import type {AxiosInstance} from "axios";
import {withMock} from "@/shared/api/utils";
import type {IWorldSearch} from "@/entities/stores";
import {wordsMock} from "./mock";

export class WordsService {
    private axiosClassic: AxiosInstance;
    private readonly isMock: boolean;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
    }

    async search(query: string): Promise<{listWords: IWorldSearch[]} | undefined> {
        return withMock<{listWords: IWorldSearch[]}>(
            () => this.axiosClassic.get(`/words/search?query=${query}`),
            {
                isMock: this.isMock,
                mockData: ({
                    listWords: wordsMock.searchWords(query)
                })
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