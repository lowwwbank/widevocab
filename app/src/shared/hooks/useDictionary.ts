import {stores} from "@/entities/stores";


export const useDictionary = () => {
    const {
        dictionaryStore: {
            words,
            isLoaded,
            error,
            offset,
            LIMIT,
            sortBy,
            total,
            nextPage,
            setOffset,
            deleteWord,
            getWords,
            updateDictionaryWords,
            changeSortBy
        }
    } = stores;
    return ({
        LIMIT,
        words,
        isLoaded,
        error,
        offset,
        sortBy,
        total,
        setOffset,
        nextPage,
        deleteWord,
        getWords,
        updateDictionaryWords,
        changeSortBy
    });
}