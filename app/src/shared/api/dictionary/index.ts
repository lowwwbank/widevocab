import type {AxiosInstance} from "axios";
import type {IResponseListDictionary} from "@/entities/stores";


export class DictionaryService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async getList(offset: number, limit: number, sortBy: "newest" | "oldest" | "az" | "za") {
        return this.axiosClassic.get<IResponseListDictionary>(`/dictionary/list?offset=${offset}&limit=${limit}&sortBy=${sortBy}`).then(
            (data) => (data.data)
        );
    }

    async deleteWord(word: string) {
        return this.axiosClassic.delete(`/dictionary/word?word=${word}`).then(
            (data) => (data.data)
        );
    }

    async getWordAudio(word: string) {
        return this.axiosClassic.get<{
            id: string | null;
            base64Audio: string;
            format: string;
            duration: number;
            word: string | null
        }>(`/dictionary/word/audio?word=${word}`).then(
            (data) => (data.data)
        );
    }
}