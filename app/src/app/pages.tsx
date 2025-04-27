import {Route, Routes} from "react-router-dom";
import {MainPage, ErrorPage} from "@/views";

export const Pages = () => (
    <Routes>
        <Route element={<MainPage/>} path="/"/>
        <Route element={<ErrorPage/>} path="/error"/>
    </Routes>
);