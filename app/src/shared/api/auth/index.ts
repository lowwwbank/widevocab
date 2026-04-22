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

    async register(
        login: string,
        email: string,
        password: string,
        lang: string,
        consentAccepted: boolean,
        consentVersion: string,
        marketingConsent: boolean
    ) {
        return this.axiosClassic.post("/auth/register", {
            login,
            email,
            password,
            language: lang,
            consentAccepted,
            consentVersion,
            marketingConsent
        }).then(
            (data) => (data.data)
        );
    }

    async verifyCode(email: string, code: string, lang: string) {
        return this.axiosClassic.post("/auth/verify-code", {
            email,
            code,
            language: lang
        }).then(
            (data) => (data.data)
        );
    }

    async resendCode(email: string, lang: string) {
        return this.axiosClassic.post("/auth/resend-code", {
            email,
            language: lang
        }).then(
            (data) => (data.data)
        );
    }

    async forgotPassword(email: string, lang: string) {
        return this.axiosClassic.post("/auth/forgot-password", {
            email,
            language: lang
        }).then(
            (data) => (data.data)
        );
    }

    async resetPassword(email: string, code: string, newPassword: string, lang: string) {
        return this.axiosClassic.post("/auth/reset-password", {
            email,
            code,
            newPassword,
            language: lang
        }).then(
            (data) => (data.data)
        );
    }
}