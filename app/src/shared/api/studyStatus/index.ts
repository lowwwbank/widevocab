import type {AxiosInstance} from "axios";


export class StudyStatusService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async getStudyStatus() {
        return this.axiosClassic.get(`/study-status`).then(data=>data.data);
    }
}