import {PropsWithChildren} from "react";
import {RootStore} from "./models/store.ts";
import { StoreContext } from "./models/StoreContext.tsx";

const rootStore = new RootStore();

export const StoreProvider = ({ children }: PropsWithChildren) => (
    <StoreContext.Provider value={rootStore}>
        {children}
    </StoreContext.Provider>
);