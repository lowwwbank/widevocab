import type {AxiosInstance} from "axios";
import {withMock} from "../utils";
import {studyMock} from "./mock";
import type {IStudyScreen} from "@/entities/stores";

export class StudyRepeatService {
    private readonly isMock: boolean;
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
    }

   
    async getNextScreen() {
        return withMock(
            () => this.axiosClassic.get<IStudyScreen>(`/study-repeat/next-screen`),
            {
                isMock: this.isMock,
                mockData: studyMock.next()
            }
        );
    }


   
    async checkChooseAnswer(word: string, selectedOptions: string): Promise<{success: boolean; correctAnswer: string;}> {
        return withMock(
            () => this.axiosClassic.post(`/study-repeat/choose-answer/check`, {word, selectedOptions}),
            {
                isMock: this.isMock,
                mockData: studyMock.checkChooseAnswer(word, selectedOptions)
            }
        );
    }

    
    async checkSpellingInput(word: string, currentInput: string, nextLetter: string): Promise<{status: boolean;}> {
        return withMock(
            () => this.axiosClassic.post(`/study-repeat/spelling-input/check`, {word, currentInput, nextLetter}),
            {
                isMock: this.isMock,
                mockData: studyMock.checkSpellingInput(word, currentInput, nextLetter)
            }
        );
    }

    async checkListenWord(audioId: string, text: string) {
        return withMock(
            () => this.axiosClassic.get(`/study-repeat/listen-word/check`, {params: {audioId, text}}),
            {
                isMock: this.isMock,
                mockData: studyMock.checkListenWord(audioId, text)
            }
        );
    }

    async checkMakePairs(word: string, translation: string) {
        return withMock(
            () => this.axiosClassic.get(`/study-repeat/make-pairs/check`, {params: {word, translation}}),
            {
                isMock: this.isMock,
                mockData: studyMock.checkMakePairs(word, translation)
            }
        );
    }
}
