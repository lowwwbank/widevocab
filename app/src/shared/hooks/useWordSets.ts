import {stores} from "@/entities/stores";


export const useWordSets = () => {
    const {
        wordSetStore: {
            sets,
            previewSets,
            pagination,
            filters,
            selectedSet,
            loading,
            addResult,
            fetchSets,
            loadMore,
            setFilter,
            fetchPreviewSets,
            fetchDetails,
            addSet,
            removeSet,
            resetSelectedSet,
            resetAddResult,
            resetCatalog,
            reset,
        },
    } = stores;
    return ({
        sets,
        previewSets,
        pagination,
        filters,
        selectedSet,
        loading,
        addResult,
        fetchSets,
        loadMore,
        setFilter,
        fetchPreviewSets,
        fetchDetails,
        addSet,
        removeSet,
        resetSelectedSet,
        resetAddResult,
        resetCatalog,
        reset,
    });
}
