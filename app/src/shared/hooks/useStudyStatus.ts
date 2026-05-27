import {stores} from "@/entities/stores";

export const useStudyStatus = () => {
    const {studyStatusStore: {status, isLoaded, error, getStatus}} = stores;
    return ({
        status,
        getStatus,
        isLoaded,
        error
    });
}
