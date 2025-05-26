import axios from 'axios';
import type {AxiosInstance, CreateAxiosDefaults} from "axios";
import {ProfileService} from "./profile";
import {TranslateService} from "./translate";
import {StudyStatusService} from "./studyStatus";
import {StudyService} from "./study";
import {StudyRepeatService} from "./studyRepeat";
import {AuthService} from "./auth";

class Services {
    public profile: ProfileService;
    public translate: TranslateService;
    public studyStatus: StudyStatusService;
    public studyService: StudyService;
    public studyRepeatService: StudyRepeatService;
    public authService: AuthService;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.profile = new ProfileService(axiosClassic, isMock);
        this.translate = new TranslateService(axiosClassic, isMock);
        this.studyStatus = new StudyStatusService(axiosClassic, isMock);
        this.studyService = new StudyService(axiosClassic, isMock);
        this.studyRepeatService = new StudyRepeatService(axiosClassic, isMock);
        this.authService = new AuthService(axiosClassic, isMock);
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