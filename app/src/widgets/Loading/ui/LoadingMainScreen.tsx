import {type FC, useEffect, useState} from "react";
import {motion, AnimatePresence} from "framer-motion";
import {observer} from "mobx-react-lite";
import {useProfile, useStudyStatus, useTranslate} from "@/shared/hooks";
import {LoadingIcon} from "@/shared/icons";
import {defaultActionError} from "../helpers/defaultActionError";

export const LoadingMainScreen: FC = observer(() => {
    const {isLoaded: isLoadedTranslation} = useTranslate();
    const {isLoaded: isLoadedProfile} = useProfile();
    const {isLoaded: isLoadedStudyStatus} = useStudyStatus();
    const [isVisible, setIsVisible] = useState(true);
    const [isLoaded, setLoaded] = useState(false);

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
    defaultActionError(["translation", "profile", "study-status"]);

    return (
        <AnimatePresence mode="wait">
            {(!isLoaded || isVisible) && (
                <motion.article
                    className="fixed inset-0 w-full h-full bg-[#292929] flex justify-center items-center z-[70]"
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
