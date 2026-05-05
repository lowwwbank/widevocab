import {useLocation} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {useAllStore} from "./useAllStore";

const SESSION_ROUTES = new Set<string>([NAVIGATION.STUDY, NAVIGATION.REPEAT_WORDS]);

const ACTIVE_SCREEN_TYPES = new Set<string>([
    "add_word",
    "remember_word",
    "choose_answer",
    "spelling_input",
    "listen_word",
    "make_pairs",
]);

export const useIsStudySessionActive = (): boolean => {
    const {pathname} = useLocation();
    const studyStore = useAllStore("studyStore");
    const studyRepeatStore = useAllStore("studyRepeatStore");

    if (!SESSION_ROUTES.has(pathname)) return false;

    const screenType = pathname === NAVIGATION.STUDY
        ? studyStore.screen?.screenType
        : studyRepeatStore.screen?.screenType;

    return screenType ? ACTIVE_SCREEN_TYPES.has(screenType) : false;
};
