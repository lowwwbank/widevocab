import type {AxiosInstance} from "axios";
import type {IStudyScreen} from "@/entities/stores";

export class StudyRepeatService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }


    async getNextScreen() {
        return this.axiosClassic.get<IStudyScreen>("/study-repeat/next-screen").then((data) => data.data);
    }



    async checkChooseAnswer(wordId: number, selectedOptions: string): Promise<{success: boolean; correctAnswer: string;}> {
        return this.axiosClassic.post("/study/choose-answer/check", {
            wordId,
            selectedOptions
        }).then((data) => data.data);
    }


    async checkSpellingInput(wordId: number, currentInput: string, nextLetter: string): Promise<{status: boolean;}> {
        return this.axiosClassic.post("/study/spelling-input/check", {
            wordId,
            currentInput,
            nextLetter
        }).then((data) => data.data);
    }

    async checkListenWord(wordId: number, text: string) {
        return this.axiosClassic.post("/study/listen-word/check", {
            wordId,
            text
        }).then((data) => data.data);
    }

    async checkMakePairs(wordId: number, translation: string) {
        return this.axiosClassic.post("/study/make-pairs/check", {
            wordId,
            translation
        }).then((data) => data.data);
    }
}
