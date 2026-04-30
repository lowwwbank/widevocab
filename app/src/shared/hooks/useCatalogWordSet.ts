import {stores} from "@/entities/stores";


export const useCatalogWordSet = () => {
    const {
        catalogWordSetStore: {
            sets,
            pagination,
            filters,
            current,
            loadingList,
            loadingDetails,
            saving,
            deleting,
            filteredSets,
            totalCount,
            fetchSets,
            fetchSet,
            createSet,
            updateSet,
            deleteSet,
            setFilter,
            resetFilters,
            reset,
            resetCurrent,
        },
    } = stores;
    return ({
        sets,
        pagination,
        filters,
        current,
        loadingList,
        loadingDetails,
        saving,
        deleting,
        filteredSets,
        totalCount,
        fetchSets,
        fetchSet,
        createSet,
        updateSet,
        deleteSet,
        setFilter,
        resetFilters,
        reset,
        resetCurrent,
    });
}
