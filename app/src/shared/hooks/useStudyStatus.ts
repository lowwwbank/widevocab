import {useStore} from "@/entities/stores";

export const useTranslate = () => {
    const {studyStatusStore: {status, isLoaded, error, getStatus, initStatus}} = useStore();
    return ({
        status,
        getStatus,
        initStatus,
        isLoaded,
        error
    });
}