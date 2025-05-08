import type {IUserProfile} from "@/entities/stores";


const createProfileMock = () => {
    const initData = ({
        "selectedLang": "ru",
        "listLanguages": { //и на стороне сервера запретить это менять
            "ru": 'Русский',
            "el": 'Ελληνικά',
            "pt": 'Português',
            "de": 'Deutsch',
            "es": 'Español',
            "it": 'Italiano'
        },
        "name": "Alexey",
        "email": "ALEXK@gmail.ru",
        "userId": "55486516", //и на стороне сервера запретить это менять
        "avatarUrl": "",
        "lastDateTraining": "11.09.2024" //на стороне сервера запретить это менять, меняется по велению бекенда
    }) as IUserProfile;
    let mockData = ({...initData});
    return ({
        getMock: () => ({...mockData}),
        update: (updates: Partial<IUserProfile>): void => {
            const updatesCopy: Partial<IUserProfile> = ({...updates});
            const protectedFields: Array<keyof IUserProfile> = ([
                "selectedLang",
                "name",
                "email",
                "avatarUrl"
            ]);
            protectedFields.forEach((field: keyof IUserProfile) => {
                if (field in updatesCopy) {
                    delete updatesCopy[field];
                }
            });
            mockData = ({...mockData, ...updatesCopy});
            console.log({mockData})
        }
    });
}

export const profileMock = createProfileMock();