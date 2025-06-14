import type {AxiosInstance} from "axios";

export class AuthService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async login(email: string, password: string, lang: string) {
        return this.axiosClassic.post("/auth/login", {
            email,
            password,
            language: lang
        }).then(
            (data) => (data.data)
        );
    }

    async register(login: string, email: string, password: string, lang: string) {
        return this.axiosClassic.post("/auth/register", {
            login,
            email,
            password,
            language: lang
        }).then(
            (data) => (data.data)
        );
    }
}