import {useStore} from "@/entities/stores";

export const useTranslate = () => {
    const {translationStore: {getTranslation, currentLang, setLang, reset, isLoaded, error, translation}} = useStore();
    return ({
        translation,
        getTranslation,
        currentLang,
        setLang,
        reset,
        isLoaded,
        error
    });
}