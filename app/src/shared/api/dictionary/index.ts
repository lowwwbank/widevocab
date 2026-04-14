import type {AxiosInstance} from "axios";
import type {IResponseListDictionary, IWordExample} from "@/entities/stores";


export class DictionaryService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async getList(offset: number, limit: number, sortBy: "newest" | "oldest" | "az" | "za") {
        return this.axiosClassic.get<IResponseListDictionary>("/dictionary/list", {
            params: {
                offset,
                limit,
                sortBy
            }
        }).then(
            (data) => (data.data)
        );
    }

    async deleteWord(word: string) {
        return this.axiosClassic.delete("/dictionary/word", {params: {word}}).then(
            (data) => (data.data)
        );
    }

    async getWordAudio(word: string) {
        return this.axiosClassic.get<{
            id: string | null;
            audioData: string;
            format: string;
            duration: number;
            word: string | null
        }>("/dictionary/word/audio", {params: {word}}).then(
            (data) => (data.data)
        );
    }

    async addExample(word: string, text: string) {
        return this.axiosClassic.post(`/dictionary/word/examples?word=${word}`, {
            text
        }).then(
            (data) => (data.data)
        );
    }

    async getExamples(word: string) {
        return this.axiosClassic.get<{examples: IWordExample[]}>(`/dictionary/word/examples?word=${word}`).then(
            (data) => (data.data.examples)
        );
    }

    async changeTranslation(word: string, translation: string) {
        return this.axiosClassic.put(`/dictionary/word/translation?word=${word}`, {
            translation
        }).then(
            (data) => (data.data)
        );
    }
}