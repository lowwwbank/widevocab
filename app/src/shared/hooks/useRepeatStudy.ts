import {stores} from "@/entities/stores";


export const useRepeatStudy = () => {
    const {studyRepeatStore: { isLoaded, error, getScreen, newScreen, screen, forgetScreen}} = stores;
    return ({
        isLoaded,
        error,
        getScreen,
        forgetScreen,
        newScreen,
        screen
    });
}