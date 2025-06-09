import axios from 'axios';
import type {AxiosInstance, CreateAxiosDefaults} from "axios";
import {WordsService} from "@/shared/api/words";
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
    public study: StudyService;
    public studyRepeat: StudyRepeatService;
    public auth: AuthService;
    public words: WordsService;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.profile = new ProfileService(axiosClassic);
        this.translate = new TranslateService(axiosClassic);
        this.studyStatus = new StudyStatusService(axiosClassic);
        this.study = new StudyService(axiosClassic, isMock);
        this.studyRepeat = new StudyRepeatService(axiosClassic, isMock);
        this.auth = new AuthService(axiosClassic, isMock);
        this.words = new WordsService(axiosClassic, isMock);
    }
}

export type ServiceType = Services;
export const apiService = new Services(
    axios.create({
            baseURL: "/api",
            withCredentials: true,
            headers: {
                'Content-Type': 'application/json'
            }            
        } as CreateAxiosDefaults
    ),
    false
);