import {type AxiosResponse} from "axios";

interface MockOptions<T> {
    isMock: boolean;
    mockData: T;
    delay?: number;
    mockError?: boolean;
}
export async function withMock<T>(
    request: () => Promise<AxiosResponse<T>>,
    options: MockOptions<T>
): Promise<T> {
    if (options.isMock) {
        return new Promise((resolve, reject) => {
            setTimeout(() => {
                if (options.mockError) {
                    reject(new Error("Mock error"));
                } else {
                    resolve(options.mockData);
                }

            }, 300);
        });
    }

    try {
        return (await request()).data;
    } catch (error) {
        console.error("Request failed:", error);
        throw error;
    }
}
