import {type FC} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {useNavigate} from "react-router-dom";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {LeagueBadge} from "@/shared/ui";
import {ExitIcon} from "@/shared/icons";
import {useLeaderboard, useTranslate} from "@/shared/hooks";
import {getLeague} from "@/shared/utils/leagues";
import {NAVIGATION} from "@/const";

const fillTemplate = (template: string | undefined, value: string): string =>
    (template ?? "").replace(/\{0\}/g, value);

export const LeagueUpModal: FC = observer(() => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {miniCard, markNotificationSeen} = useLeaderboard();

    const notification = miniCard?.pendingLeagueNotification ?? null;

    const handleClose = () => {
        void markNotificationSeen();
    };

    const handleOpen = () => {
        void markNotificationSeen();
        navigate(NAVIGATION.LEADERBOARD);
    };

    const heroGradient = notification ? getLeague(notification.id).gradient : "";

    return (
        <AnimatePresence>
            {notification && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="fixed inset-0 z-40 bg-[rgba(111,105,105,0.45)] flex justify-center items-center px-4"
                    onClick={handleClose}
                    role="presentation"
                >
                    <motion.article
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                        transition={{duration: 0.2}}
                        onClick={(e) => e.stopPropagation()}
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="league-up-title"
                        className={cn(
                            "w-full sm:w-[480px] sm:h-[520px]",
                            "bg-[#1D1A1A] rounded-[20px]",
                            "shadow-[-2px_4px_24px_4px_rgba(0,0,0,0.55)]",
                            "flex flex-col overflow-hidden",
                        )}
                    >
                        <div
                            className="relative flex items-center justify-center h-[160px] sm:h-[200px]"
                            style={{background: heroGradient}}
                        >
                            <LeagueBadge leagueId={notification.id} size="hero"/>
                            <button
                                type="button"
                                onClick={handleClose}
                                aria-label={translation["widget.leagueUpModal.later"] ?? "Close"}
                                className={cn(
                                    "absolute top-4 right-4 sm:top-5 sm:right-5",
                                    "text-white hover:opacity-70 transition-opacity duration-150",
                                    "p-1 cursor-pointer",
                                )}
                            >
                                <ExitIcon/>
                            </button>
                        </div>

                        <div className="flex-1 flex flex-col gap-4 text-center px-6 py-5 sm:px-8 sm:py-7">
                            <h2
                                id="league-up-title"
                                className="text-[20px] sm:text-[24px] text-white leading-tight"
                            >
                                {fillTemplate(
                                    translation["widget.leagueUpModal.title"],
                                    notification.name,
                                )}
                            </h2>
                            <p className="text-[14px] sm:text-[16px] text-[#E4E4E4] leading-[1.5]">
                                {translation["widget.leagueUpModal.description"]}
                            </p>
                        </div>

                        <div className="flex flex-col items-center gap-2 px-6 pb-5 sm:px-8 sm:pb-6">
                            <button
                                type="button"
                                onClick={handleOpen}
                                className={cn(
                                    "w-full h-[44px]",
                                    "bg-[#F96443] rounded-[10px] text-white",
                                    "text-[16px]",
                                    "transition-opacity duration-200 hover:opacity-90 cursor-pointer",
                                )}
                            >
                                {translation["widget.leagueUpModal.cta"]}
                            </button>
                            <button
                                type="button"
                                onClick={handleClose}
                                className={cn(
                                    "text-[14px] text-[#A5A5A5]",
                                    "px-4 py-2",
                                    "transition-colors duration-150 hover:text-white cursor-pointer",
                                )}
                            >
                                {translation["widget.leagueUpModal.later"]}
                            </button>
                        </div>
                    </motion.article>
                </motion.div>
            )}
        </AnimatePresence>
    );
});
