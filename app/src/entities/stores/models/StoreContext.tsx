import {createContext, useContext} from 'react';
import type {RootStore} from './store.ts';

const StoreContext = createContext<RootStore | null>(null);

export const useStore = (): RootStore => {
    const context = useContext(StoreContext);
    if (!context) {
        throw new Error('useStore must be used within a StoreProvider.');
    }
    return context;
};

export {StoreContext};