import type {AxiosInstance} from "axios";
import type {IStudyScreen, IStudyWord} from "@/entities/stores";

export class StudyService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    // Получить следующий экран
    async getNextScreen() {
        return this.axiosClassic.get<IStudyScreen>(`/study/next-screen`).then(
            (data) => (data.data)
        );
    }

    // Отправить выбранные слова для изучения
    async addSelectedWords(selectedWords: Array<{ word: string, translation: string }>) {
        return this.axiosClassic.post(`/study/add-word/selected`, {selectedWords}).then(
            (data) => (data.data)
        );
    }

    // Получение дополнительного списка слов для добавления
    async getNextAddWordList() {
        return this.axiosClassic.get<IStudyWord[]>(`/study/add-word/next-list`).then(
            (data) => (data.data)
        );
    }

    // Проверка выбранных слов для "Choose an answer option"
    async checkChooseAnswer(word: string, selectedOptions: string): Promise<{success: boolean; correctAnswer: string;}> {
        return this.axiosClassic.post(`/study/choose-answer/check`, {word, selectedOptions}).then(
            (data) => (data.data)
        );
    }

    // Проверка введённой буквы (spelling input)
    async checkSpellingInput(word: string, currentInput: string, nextLetter: string): Promise<{status: boolean;}> {
        return this.axiosClassic.post(`/study/spelling-input/check`, {word, currentInput, nextLetter}).then(
            (data) => (data.data)
        );
    }

    // Проверка введённого слова (listen word)
    async checkListenWord(audioId: string, text: string):Promise<{status: boolean;}> {
        return this.axiosClassic.get(`/study/listen-word/check`, {params: {audioId, text}}).then(
            (data) => (data.data)
        );
    }

    // Проверка пары (make pairs)
    async checkMakePairs(word: string, translation: string):Promise<{status: boolean;}> {
        return this.axiosClassic.get(`/study/make-pairs/check`, {params: {word, translation}}).then(
            (data) => (data.data)
        );
    }
}