import type {AxiosInstance} from "axios";
import type {IWordsSearchResult} from "@/entities/stores";

export class WordsService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async search(query: string): Promise<IWordsSearchResult | undefined> {
        return this.axiosClassic.get<IWordsSearchResult>(`/words/search?query=${query}`).then((data)=> data.data);
    }
    async addStudy(query: string, translation?: string): Promise<{ ok: boolean; }>  {
        return this.axiosClassic.post(`/words/add-study?query=${query}`, {state: "study", translation}).then((data)=> data.data);
    }
    async addTranslate(query: string, translation: string): Promise<{ ok: boolean }>  {
        return this.axiosClassic.post(`/words/add-study?query=${query}`, {state: "study", translation}).then((data)=> data.data);
    }
}