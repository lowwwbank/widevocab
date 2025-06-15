import {type RootStores, stores} from "@/entities/stores/models/stores";

export const useAllStore = <K extends keyof RootStores>(storeKey: K): RootStores[K] => {
    return stores[storeKey];
};