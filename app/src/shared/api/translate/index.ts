import type {AxiosInstance} from "axios";

export class TranslateService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async getTranslate(lang: string): Promise<Record<string, string> | undefined> {
        return this.axiosClassic.get(`/translate/${lang}`).then(data => data.data)
    }
}