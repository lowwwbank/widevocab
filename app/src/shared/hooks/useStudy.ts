import {stores} from "@/entities/stores";


export const useStudy = () => {
    const {studyStore: { isLoaded, error, getScreen, newScreen, screen}} = stores;
    return ({
        isLoaded,
        error,
        getScreen,
        newScreen,
        screen
    });
}