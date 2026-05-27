import type {AxiosInstance} from "axios";
import type {IUserProfile, IUserProfileEdit} from "@/entities/stores";


export class ProfileService {
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance) {
        this.axiosClassic = axiosClassic;
    }

    async getProfile() {
        return this.axiosClassic.get<IUserProfile>("/profile").then(
            (data) => (data.data)
        );
    }

    async uploadAvatar(file: File) {
        const formData = new FormData();
        formData.append("file", file as unknown as Blob);
        return this.axiosClassic.post<{ id: string }>("/profile/avatar", formData, {
            headers: {
                "Content-Type": "multipart/form-data"
            },
        }).then(
            (data) => (data.data)
        )
    }

    async editProfile(data: Partial<IUserProfileEdit>) {
        return this.axiosClassic.put("/profile", data).then(
            (data) => (data.data)
        );
    }
    async deleteProfile() {
        return this.axiosClassic.delete("/profile").then(
            (data) => (data.data)
        );
    }

    async changeStudyLanguage(studyLanguage: string) {
        return this.axiosClassic.put("/profile/study-language", { studyLanguage }).then(
            (data) => (data.data)
        );
    }

    async changeNativeLanguage(nativeLanguage: string) {
        return this.axiosClassic.put("/profile/native-language", { nativeLanguage }).then(
            (data) => (data.data)
        );
    }

    async exitProfile() {
        return this.axiosClassic.get("/profile/exit")
    }
}