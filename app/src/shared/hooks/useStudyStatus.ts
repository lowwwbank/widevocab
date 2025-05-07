import {stores} from "@/entities/stores";

export const useStudyStatus = () => {
    const {studyStatusStore: {status, isLoaded, error, getStatus, initStatus}} = stores;
    return ({
        status,
        getStatus,
        initStatus,
        isLoaded,
        error
    });
}