import {Route, Routes} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {PageMain} from "./(main)/page";
import {PageStudy} from "./(main)/study/page";
import {PageError} from "./error/page";

export const Pages = () => (
    <Routes>
        <Route element={<PageMain/>} path={NAVIGATION.LK}/>
        <Route element={<PageStudy/>} path={NAVIGATION.STUDY}/>
        <Route element={<PageError/>} path={NAVIGATION.ERROR}/>
    </Routes>
);