import {stores} from "@/entities/stores";


export const useProfile = () => {
    const {profileStore: {profile, isLoaded, error, getProfile, newProfile, changeStudyLanguage, changeNativeLanguage}} = stores;
    return ({
        profile,
        isLoaded,
        error,
        getProfile,
        newProfile,
        changeStudyLanguage,
        changeNativeLanguage
    });
}