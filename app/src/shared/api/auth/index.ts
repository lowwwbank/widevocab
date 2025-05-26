import type {AxiosInstance} from "axios";
import {withMock} from "@/shared/api/utils";
import {authMock} from "./mock";


export class AuthService {
    private readonly isMock: boolean;
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
    }

    async login(email: string, password: string, lang: string) {
        return withMock(
            () => this.axiosClassic.post(`/auth/login`, {
                email,
                password,
                language: lang
            }),
            {
                isMock: this.isMock,
                mockData: authMock.login()
            }
        );
    }

    async register(name: string, email: string, password: string, lang: string) {
        return withMock(
            () => this.axiosClassic.put(`/auth/register`, {
                name,
                email,
                password,
                language: lang
            }),
            {
                isMock: this.isMock,
                mockData: authMock.register()
            }
        );
    }
}