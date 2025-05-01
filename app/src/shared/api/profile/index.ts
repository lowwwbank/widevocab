import type {AxiosInstance} from "axios";


export class ProfileService {
    // private readonly isMock: boolean;
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        // this.isMock = isMock;
        console.log({isMock})
    }

    async getProfile() {
        const data = await this.axiosClassic.get('/profile');
        return data.data;
    }

    async uploadAvatar(file: File) {
        const formData = new FormData();
        formData.append('file', file as unknown as Blob);
        return (await this.axiosClassic.post<{ id: string }>('/profile/avatar', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            },
        })).data;
    }

    async editProfile(data: object) {
        return (await this.axiosClassic.put('/profile', data)).data;
    }
    async deleteProfile(userId: string) {
        return (await this.axiosClassic.delete(`/profile/${userId}`)).data;
    }
}