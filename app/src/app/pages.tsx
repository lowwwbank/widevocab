import {lazy, Suspense} from "react";
import {Route, Routes, useLocation} from "react-router-dom";
import {ErrorBoundary} from "react-error-boundary";
import {NAVIGATION} from "@/const";
import {GlobalErrorFallback} from "@/shared/ui";

const PageAuth = lazy(() => import("./auth/page"));
const PageLKMain = lazy(() => import("./(main)/page"));
const PageStudy = lazy(() => import("./(main)/study/page"));
const PageRepeatWords = lazy(() => import("./(main)/repeat-words/page"));
const PageWordSets = lazy(() => import("./(main)/word-sets/page"));
const PageLeaderboard = lazy(() => import("./(main)/leaderboard/page"));
const PageAdminWordSets = lazy(() => import("./(main)/admin/word-sets/page"));
const PageAdminWordSetNew = lazy(() => import("./(main)/admin/word-sets/new/page"));
const PageAdminWordSetEdit = lazy(() => import("./(main)/admin/word-sets/[id]/edit/page"));
const PagePrivacyPolicy = lazy(() => import("./legal/privacy-policy/page"));
const PageTerms = lazy(() => import("./legal/terms/page"));
const PageError = lazy(() => import("./error/page"));

export const Pages = () => {
    const {pathname} = useLocation();
    return (
        <ErrorBoundary FallbackComponent={GlobalErrorFallback} resetKeys={[pathname]}>
            <Suspense fallback={null}>
                <Routes>
                    <Route element={<PageAuth/>} path={NAVIGATION.AUTH + "/*"}/>
                    <Route element={<PageLKMain/>} path={NAVIGATION.LK}/>
                    <Route element={<PageStudy/>} path={NAVIGATION.STUDY}/>
                    <Route element={<PageRepeatWords/>} path={NAVIGATION.REPEAT_WORDS}/>
                    <Route element={<PageWordSets/>} path={NAVIGATION.WORD_SETS}/>
                    <Route element={<PageLeaderboard/>} path={NAVIGATION.LEADERBOARD}/>
                    <Route element={<PageAdminWordSets/>} path={NAVIGATION.ADMIN_WORD_SETS}/>
                    <Route element={<PageAdminWordSetNew/>} path={NAVIGATION.ADMIN_WORD_SET_NEW}/>
                    <Route element={<PageAdminWordSetEdit/>} path="/admin/word-sets/:id/edit"/>
                    <Route element={<PagePrivacyPolicy/>} path={NAVIGATION.PRIVACY_POLICY}/>
                    <Route element={<PageTerms/>} path={NAVIGATION.TERMS}/>
                    <Route element={<PageError/>} path={NAVIGATION.ERROR}/>
                </Routes>
            </Suspense>
        </ErrorBoundary>
    );
};