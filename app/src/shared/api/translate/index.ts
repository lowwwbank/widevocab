import type {AxiosInstance} from "axios";
import {withMock} from "../utils";
import {translateMock} from "./mock";


export class TranslateService {
    private axiosClassic: AxiosInstance;
    private readonly isMock: boolean;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
    }

    async getTranslate(lang: string): Promise<Record<string, string> | undefined> {
        return await withMock(
            () => this.axiosClassic.get(`/translate/${lang}`),
            {
                isMock: this.isMock,
                mockData: translateMock(lang)
            }
        );
    }
}