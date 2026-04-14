import type {AxiosInstance} from "axios";
import type {IWorldSearch} from "@/entities/stores";

export class WordsService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async search(query: string): Promise<{listWords: IWorldSearch[]} | undefined> {
        return this.axiosClassic.get<{listWords: IWorldSearch[]}>(`/words/search?query=${query}`).then((data)=> data.data);
    }
    async addStudy(query: string, translation?: string): Promise<{ ok: boolean; }>  {
        return this.axiosClassic.post(`/words/add-study?query=${query}`, {state: "study", translation}).then((data)=> data.data);
    }
    async addTranslate(query: string, translation: string): Promise<{ ok: boolean }>  {
        return this.axiosClassic.post(`/words/add-study?query=${query}`, {state: "study", translation}).then((data)=> data.data);
    }
}