import axios from "axios";
import type {AxiosInstance, CreateAxiosDefaults} from "axios";
import {WordsService} from "./words";
import {ProfileService} from "./profile";
import {TranslateService} from "./translate";
import {StudyStatusService} from "./studyStatus";
import {StudyService} from "./study";
import {StudyRepeatService} from "./studyRepeat";
import {AuthService} from "./auth";
import {DictionaryService} from "./dictionary";

class Services {
    public profile: ProfileService;
    public translate: TranslateService;
    public studyStatus: StudyStatusService;
    public study: StudyService;
    public studyRepeat: StudyRepeatService;
    public auth: AuthService;
    public words: WordsService;
    public dictionary: DictionaryService;

    constructor(axiosClassic: AxiosInstance) {
        this.profile = new ProfileService(axiosClassic);
        this.translate = new TranslateService(axiosClassic);
        this.studyStatus = new StudyStatusService(axiosClassic);
        this.study = new StudyService(axiosClassic);
        this.studyRepeat = new StudyRepeatService(axiosClassic);
        this.auth = new AuthService(axiosClassic);
        this.words = new WordsService(axiosClassic);
        this.dictionary = new DictionaryService(axiosClassic);
    }
}

export type ServiceType = Services;
export const apiService = new Services(
    axios.create({
            baseURL: "/api",
            withCredentials: true,
            headers: {
                "Content-Type": "application/json"
            }            
        } as CreateAxiosDefaults
    )
);