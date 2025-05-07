import {stores} from "@/entities/stores";

export const useTranslate = () => {
    const {translationStore: {getTranslation, currentLang, setLang, changeLang, isLoaded, error, translation}} = stores;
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