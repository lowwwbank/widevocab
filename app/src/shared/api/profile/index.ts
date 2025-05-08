import type {AxiosInstance} from "axios";
import {withMock} from "@/shared/api/utils";
import type {IUserProfile} from "@/entities/stores";
import {profileMock} from "./mock";


export class ProfileService {
    private readonly isMock: boolean;
    private axiosClassic: AxiosInstance;

    constructor(axiosClassic: AxiosInstance, isMock: boolean) {
        this.axiosClassic = axiosClassic;
        this.isMock = isMock;
    }

    async getProfile() {
        return withMock(
            () => this.axiosClassic.get(`/profile`),
            {
                isMock: this.isMock,
                mockData: profileMock.getMock()
            }
        );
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

    async editProfile(data: Partial<IUserProfile>) {
        return withMock(
            () => this.axiosClassic.put(`/profile`, data),
            {
                isMock: this.isMock,
                mockData: profileMock.update(data)
            }
        );
    }
    async deleteProfile(userId: string) {
        return (await this.axiosClassic.delete(`/profile/${userId}`)).data;
    }
}