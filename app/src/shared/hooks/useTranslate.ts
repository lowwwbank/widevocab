import {stores} from "@/entities/stores";

export const useTranslate = () => {
    const {translationStore: {getTranslation, currentLang, setLang, changeLang, isLoaded, error, translation, editLang}} = stores;
    return ({
        translation,
        getTranslation,
        currentLang,
        setLang,
        changeLang,
        editLang,
        isLoaded,
        error
    });
}