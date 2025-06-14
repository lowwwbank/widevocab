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


   
    async checkChooseAnswer(word: string, selectedOptions: string): Promise<{success: boolean; correctAnswer: string;}> {
        return this.axiosClassic.post("/study/choose-answer/check", {
            word,
            selectedOptions
        }).then((data) => data.data);
    }

    
    async checkSpellingInput(word: string, currentInput: string, nextLetter: string): Promise<{status: boolean;}> {
        return this.axiosClassic.post("/study/spelling-input/check", {
            word,
            currentInput,
            nextLetter
        }).then((data) => data.data);
    }

    async checkListenWord(audioId: string, text: string) {
        return this.axiosClassic.post("/study/listen-word/check", {
            params: {
                audioId,
                text
            }
        }).then((data) => data.data);
    }

    async checkMakePairs(word: string, translation: string) {
        return this.axiosClassic.post("/study/make-pairs/check", {
            params: {
                word,
                translation
            }
        }).then((data) => data.data);
    }
}
