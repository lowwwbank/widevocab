import {lazy, Suspense} from "react";
import {Route, Routes} from "react-router-dom";
import {NAVIGATION} from "@/const";

const PageAuth = lazy(() => import("./auth/page"));
const PageLKMain = lazy(() => import("./(main)/page"));
const PageStudy = lazy(() => import("./(main)/study/page"));
const PageRepeatWords = lazy(() => import("./(main)/repeat-words/page"));
const PageWordSets = lazy(() => import("./(main)/word-sets/page"));
const PageLeaderboard = lazy(() => import("./(main)/leaderboard/page"));
const PageError = lazy(() => import("./error/page"));

export const Pages = () => (
    <Suspense fallback={null}>
        <Routes>
            <Route element={<PageAuth/>} path={NAVIGATION.AUTH + "/*"}/>
            <Route element={<PageLKMain/>} path={NAVIGATION.LK}/>
            <Route element={<PageStudy/>} path={NAVIGATION.STUDY}/>
            <Route element={<PageRepeatWords/>} path={NAVIGATION.REPEAT_WORDS}/>
            <Route element={<PageWordSets/>} path={NAVIGATION.WORD_SETS}/>
            <Route element={<PageLeaderboard/>} path={NAVIGATION.LEADERBOARD}/>
            <Route element={<PageError/>} path={NAVIGATION.ERROR}/>
        </Routes>
    </Suspense>
);