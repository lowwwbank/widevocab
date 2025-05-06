import {store} from "@/entities/stores";

export const useStudyStatus = () => {
    const {studyStatusStore: {status, isLoaded, error, getStatus, initStatus}} = store;
    return ({
        status,
        getStatus,
        initStatus,
        isLoaded,
        error
    });
}