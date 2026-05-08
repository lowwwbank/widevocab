import type {AxiosInstance} from "axios";
import type {IStudyAddWordListResponse, IStudyScreen} from "@/entities/stores";

export class StudyService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }


    async deleteSession() {
        return this.axiosClassic.delete("/study/session").then(
            (data) => (data.data)
        );
    }

    async getNextScreen() {
        return this.axiosClassic.get<IStudyScreen>("/study/next-screen").then(
            (data) => (data.data)
        );
    }

    async addSelectedWords(selectedWords: Array<{ wordId: number, word: string, translation: string }>) {
        return this.axiosClassic.post("/study/add-word/selected", {selectedWords}).then(
            (data) => (data.data)
        );
    }

    async getNextAddWordList() {
        return this.axiosClassic.get<IStudyAddWordListResponse>("/study/add-word/next-list").then(
            (data) => (data.data)
        );
    }

    async checkChooseAnswer(wordId: number, selectedOptions: string): Promise<{success: boolean; correctAnswer: string;}> {
        return this.axiosClassic.post("/study/choose-answer/check", {wordId, selectedOptions}).then(
            (data) => (data.data)
        );
    }

    async checkSpellingInput(wordId: number, currentInput: string, nextLetter: string): Promise<{status: boolean;}> {
        return this.axiosClassic.post("/study/spelling-input/check", {wordId, currentInput, nextLetter}).then(
            (data) => (data.data)
        );
    }

    async checkListenWord(wordId: number, text: string):Promise<{status: boolean;}> {
        return this.axiosClassic.post("/study/listen-word/check", {wordId, text}).then(
            (data) => (data.data)
        );
    }

    async helpListenWord(audioId: string | null, word: string): Promise<{ help: string; }> {
        return this.axiosClassic.post("/study/listen-word/help", {audioId, word}).then(
            (data) => (data.data)
        );
    }

    async checkMakePairs(wordId: number, translation: string):Promise<{status: boolean;}> {
        return this.axiosClassic.post("/study/make-pairs/check", {wordId, translation}).then(
            (data) => (data.data)
        );
    }

    async checkRememberWord(wordId: number) {
        return this.axiosClassic.post("/study/remember-word/check", {wordId}).then(
            (data) => (data.data)
        );
    }
}
