import type {AxiosInstance} from "axios";
import type {IStudyScreen, IStudyWord} from "@/entities/stores";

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

    // Получить следующий экран
    async getNextScreen() {
        return this.axiosClassic.get<IStudyScreen>("/study/next-screen").then(
            (data) => (data.data)
        );
    }

    // Отправить выбранные слова для изучения
    async addSelectedWords(selectedWords: Array<{ wordId: number, word: string, translation: string }>) {
        return this.axiosClassic.post("/study/add-word/selected", {selectedWords}).then(
            (data) => (data.data)
        );
    }

    // Получение дополнительного списка слов для добавления
    async getNextAddWordList() {
        return this.axiosClassic.get<IStudyWord[]>("/study/add-word/next-list").then(
            (data) => (data.data)
        );
    }

    // Проверка выбранных слов для "Choose an answer option"
    async checkChooseAnswer(wordId: number, selectedOptions: string): Promise<{success: boolean; correctAnswer: string;}> {
        return this.axiosClassic.post("/study/choose-answer/check", {wordId, selectedOptions}).then(
            (data) => (data.data)
        );
    }

    // Проверка введённой буквы (spelling input)
    async checkSpellingInput(wordId: number, currentInput: string, nextLetter: string): Promise<{status: boolean;}> {
        return this.axiosClassic.post("/study/spelling-input/check", {wordId, currentInput, nextLetter}).then(
            (data) => (data.data)
        );
    }

    // Проверка введённого слова (listen word)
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

    // Проверка пары (make pairs)
    async checkMakePairs(wordId: number, translation: string):Promise<{status: boolean;}> {
        return this.axiosClassic.post("/study/make-pairs/check", {wordId, translation}).then(
            (data) => (data.data)
        );
    }

    // Информирование бекенда о повторении
    async checkRememberWord(wordId: number) {
        return this.axiosClassic.post("/study/remember-word/check", {wordId}).then(
            (data) => (data.data)
        );
    }
}
