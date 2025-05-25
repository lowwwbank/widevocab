import {Route, Routes} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {PageMain} from "./(main)/page";
import {PageAuth} from "./auth/page";
import {PageStudy} from "./(main)/study/page";
import {PageError} from "./error/page";
import {PageRepeatWords} from "./(main)/repeat-words/page";

export const Pages = () => (
    <Routes>
        <Route element={<PageAuth/>} path={NAVIGATION.AUTH+"/*"}/>
        <Route element={<PageMain/>} path={NAVIGATION.LK}/>
        <Route element={<PageStudy/>} path={NAVIGATION.STUDY}/>
        <Route element={<PageRepeatWords/>} path={NAVIGATION.REPEAT_WORDS}/>
        <Route element={<PageError/>} path={NAVIGATION.ERROR}/>
    </Routes>
);