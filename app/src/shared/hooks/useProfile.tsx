import {useStore} from "@/entities/stores";


export const useProfile = () => {
    const {profileStore: {profile, isLoaded, error, getProfile}} = useStore();
    return ({
        profile,
        isLoaded,
        error,
        getProfile
    });
}