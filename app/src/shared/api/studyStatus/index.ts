
import type {AxiosInstance} from "axios";
import {withMock} from "@/shared/api/utils.ts";
import {studyStatusMock} from "./mock.ts";


export class StudyStatusService {
    private readonly isMock: boolean;
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
        console.log({isMock})
    }

    async getStudyStatus() {
        return withMock(
            () => this.axiosClassic.get(`/study-status`),
            {
                isMock: this.isMock,
                mockData: studyStatusMock()
            }
        );
    }
}