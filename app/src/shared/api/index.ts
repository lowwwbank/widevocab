import axios from 'axios';
import type {AxiosInstance, CreateAxiosDefaults} from "axios";
import {ProfileService} from "./profile";
import {TranslateService} from "./translate";
import {StudyStatusService} from "./studyStatus";

class Services {
    public profile: ProfileService;
    public translate: TranslateService;
    public studyStatus: StudyStatusService;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.profile = new ProfileService(axiosClassic, isMock);
        this.translate = new TranslateService(axiosClassic, isMock);
        this.studyStatus = new StudyStatusService(axiosClassic, isMock);
    }
}

export type ServiceType = Services;
export const apiService = new Services(
    axios.create({
            baseURL: "/api",
            withCredentials: true,
        } as CreateAxiosDefaults
    ),
    true
);