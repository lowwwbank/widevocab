import {stores} from "@/entities/stores";


export const useErrors = () => {
    const {errorStore: {errors, addError, clearErrors, subscribe, unsubscribe}} = stores;
    return ({
        errors,
        addError,
        clearErrors,
        subscribeError: subscribe,
        unsubscribeError: unsubscribe
    });
}