import type {AxiosInstance} from "axios";
import {withMock} from "../utils";
import {studyMock} from "./mock";
import {IStudyScreen, IStudyWord} from "@/entities/stores";

export class StudyService {
    private readonly isMock: boolean;
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
    }

    // Получить следующий экран
    async getNextScreen() {
        return withMock(
            () => this.axiosClassic.get<IStudyScreen>(`/study/next-screen`),
            {
                isMock: this.isMock,
                mockData: studyMock.next()
            }
        );
    }

    // Отправить выбранные слова для изучения
    async addSelectedWords(selectedWords: Array<{ word: string, translation: string }>) {
        return withMock(
            () => this.axiosClassic.post(`/study/add-word/selected`, {selectedWords}),
            {
                isMock: this.isMock,
                mockData: ({success: true})
            }
        );
    }

    // Получить дополнительный список слов для добавления
    async getNextAddWordList() {
        return withMock(
            () => this.axiosClassic.get<IStudyWord[]>(`/study/add-word/next-list`),
            {
                isMock: this.isMock,
                mockData: studyMock.getAddWordNextList()
            }
        );
    }

    // Проверка выбранных слов (choose answer)
    async checkChooseAnswer(word: string, selectedOptions: string) {
        return withMock(
            () => this.axiosClassic.post(`/study/choose-answer/check`, {word, selectedOptions}),
            {
                isMock: this.isMock,
                mockData: {success: true}
            }
        );
    }

    // Проверка введённой буквы (spelling input)
    async checkSpellingInput(word: string, currentInput: string, nextLetter: string) {
        return withMock(
            () => this.axiosClassic.post(`/study/spelling-input/check`, {word, currentInput, nextLetter}),
            {
                isMock: this.isMock,
                mockData: {status: true, position: 0, remainingLetters: {}}
            }
        );
    }

    // Проверка введённого слова (listen word)
    async checkListenWord(audioId: string, text: string) {
        return withMock(
            () => this.axiosClassic.get(`/study/listen-word/check`, {params: {audioId, text}}),
            {
                isMock: this.isMock,
                mockData: {status: true}
            }
        );
    }

    // Проверка пары (make pairs)
    async checkMakePairs(word: string, translation: string) {
        return withMock(
            () => this.axiosClassic.get(`/study/make-pairs/check`, {params: {word, translation}}),
            {
                isMock: this.isMock,
                mockData: {status: true}
            }
        );
    }
}