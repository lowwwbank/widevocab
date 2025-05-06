import {store} from "@/entities/stores";

export const useTranslate = () => {
    const {translationStore: {getTranslation, currentLang, setLang, changeLang, isLoaded, error, translation}} = store;
    return ({
        translation,
        getTranslation,
        currentLang,
        setLang,
        changeLang,
        isLoaded,
        error
    });
}