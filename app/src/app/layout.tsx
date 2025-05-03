import {type NavigateOptions, useHref, useNavigate} from "react-router-dom";
import {HeroUIProvider} from "@heroui/system";
import {Pages} from "./pages.tsx";
import {StoreProvider} from "@/entities/stores";


declare module "@react-types/shared" {
    interface RouterConfig {
        routerOptions: NavigateOptions;
    }
}

export const Layout = () => {
    const navigate = useNavigate();
    return (
        <HeroUIProvider navigate={navigate} useHref={useHref}>
            <StoreProvider>
                <Pages/>
            </StoreProvider>
        </HeroUIProvider>
    );
}