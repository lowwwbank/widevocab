import {type FC, useEffect, useState} from "react";
import {motion, AnimatePresence} from "framer-motion";
import {observer} from "mobx-react-lite";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import {useErrors, useProfile, useStudyStatus, useTranslate} from "@/shared/hooks";
import {LoadingIcon} from "@/shared/icons";
import type {IAlarmError} from "@/entities/stores";

export const LoadingMainScreen: FC = observer(() => {
    const {isLoaded: isLoadedTranslation} = useTranslate();
    const {isLoaded: isLoadedProfile} = useProfile();
    const {isLoaded: isLoadedStudyStatus} = useStudyStatus();
    const {subscribeError, unsubscribeError} = useErrors();
    const [isVisible, setIsVisible] = useState(true);
    const [isLoaded, setLoaded] = useState(false);
    const navigate = useNavigate();

    const loadingStates = [
        isLoadedTranslation,
        isLoadedProfile,
        isLoadedStudyStatus
    ];

    const [progress, setProgress] = useState(loadingStates.filter(Boolean).length);

    useEffect(() => {
        const completedStates = loadingStates.filter(Boolean).length;
        setProgress(Math.round((completedStates / loadingStates.length) * 100));
        setLoaded(completedStates === loadingStates.length);
    }, [loadingStates]);

    useEffect(() => {
        if (progress === 100) {
            const timer = setTimeout(() => {
                setIsVisible(false);
            }, 150);
            return () => clearTimeout(timer);
        }
    }, [progress]);

    const actionError = (error: IAlarmError) => {
        console.log({error}, error.status)
        return (
            error.status === "403"
                ? navigate(NAVIGATION.AUTH)
                : navigate(NAVIGATION.ERROR)
        );
    }
    useEffect(() => {
        subscribeError("*", actionError)
        subscribeError("*", actionError, "profile")
        return () => {
            unsubscribeError("*", actionError)
        }
    }, [])    

    return (
        <AnimatePresence mode="wait">
            {(!isLoaded || isVisible) && (
                <motion.article
                    className="fixed inset-0 w-full h-full bg-[#292929] flex justify-center items-center z-50"
                >
                    <motion.div
                        className="flex flex-col items-center"
                        initial={{scale: 0.8, opacity: 0}}
                        animate={{scale: 1, opacity: 1}}
                        exit={{scale: 0.8, opacity: 0}}
                        transition={{duration: 0.3, delay: 0.2}}
                    >
                        <LoadingIcon progress={progress}/>
                        <div className="flex items-center">
                            <span className="text-white text-lg font-normal">Loading {progress}%</span>
                        </div>
                    </motion.div>
                </motion.article>
            )}
        </AnimatePresence>
    );
})
