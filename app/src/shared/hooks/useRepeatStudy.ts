import {stores} from "@/entities/stores";


export const useRepeatStudy = () => {
    const {studyRepeatStore: { isLoaded, error, getScreen, newScreen, screen}} = stores;
    return ({
        isLoaded,
        error,
        getScreen,
        newScreen,
        screen
    });
}