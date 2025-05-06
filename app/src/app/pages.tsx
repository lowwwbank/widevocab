import {Route, Routes} from "react-router-dom";
import {PageMain} from "./(main)/page";
import {PageError} from "./error/page.tsx";

export const Pages = () => (
    <Routes>
        <Route element={<PageMain/>} path="/"/>
        <Route element={<PageError/>} path="/error"/>
    </Routes>
);