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

    async deleteWord(wordId: number) {
        return this.axiosClassic.delete(`/dictionary/word/${wordId}`).then(
            (data) => (data.data)
        );
    }

    async getWordAudio(wordId: number) {
        return this.axiosClassic.get<{
            id: string | null;
            audioData: string;
            format: string;
            duration: number;
            word: string | null
        }>(`/dictionary/word/${wordId}/audio`).then(
            (data) => (data.data)
        );
    }

    async addExample(wordId: number, text: string) {
        return this.axiosClassic.post(`/dictionary/word/${wordId}/examples`, {
            text
        }).then(
            (data) => (data.data)
        );
    }

    async deleteExample(wordId: number, exampleId: string) {
        return this.axiosClassic.delete(`/dictionary/word/${wordId}/examples/${exampleId}`).then(
            (data) => (data.data)
        );
    }

    async getExamples(wordId: number) {
        return this.axiosClassic.get<{examples: IWordExample[]}>(`/dictionary/word/${wordId}/examples`).then(
            (data) => (data.data.examples)
        );
    }

    async changeTranslation(wordId: number, translation: string) {
        return this.axiosClassic.put(`/dictionary/word/${wordId}/translation`, {
            translation
        }).then(
            (data) => (data.data)
        );
    }
}
