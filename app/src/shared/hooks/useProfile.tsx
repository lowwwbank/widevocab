import {store} from "@/entities/stores";


export const useProfile = () => {
    const {profileStore: {profile, isLoaded, error, getProfile}} = store;
    return ({
        profile,
        isLoaded,
        error,
        getProfile
    });
}