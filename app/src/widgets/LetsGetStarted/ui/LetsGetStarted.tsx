import {useState} from "react";
import {observer} from "mobx-react-lite";
import {Button} from "@/shared/ui"
import {useProfile, useTranslate} from "@/shared/hooks";
import {replacePlaceholders} from "@/shared/utils/template";
import {MoreDetails} from "./Modal";
import {Link} from "react-router-dom";
import {cn} from "@heroui/react";
import {NAVIGATION} from "@/const";

export const LetsGetStarted = observer(() => {
    const [isOpen, setOpen] = useState<boolean>(false);
    const {translation, isLoaded} = useTranslate();
    const {profile, isLoaded: isLoadedProfile} = useProfile();
    return (
        <article className={cn(
            "rounded-[12px] md:rounded-[20px]",
            "w-full min-w-[300px] xl:w-3/5 bg-[#292929] min-h-[220px] md:min-h-[262px]",
            "p-[15px] sm:p-[20px] md:p-[25px]",
            "pr-[15px] sm:pr-[20px] md:pr-[45px] text-white",
        )}>
            <div className={cn("text-[18px] sm:text-[22px] md:text-[25px] lg:text-[30px] font-medium")}>
                {translation["widget.LetsGetStarted.title"]}
            </div>

            <div className={cn(
                "text-[12px] sm:text-[13px] md:text-[16px]",
                "text-gray-2 pt-[8px] sm:pt-[10px] md:pt-[15px]",
                "min-h-[50px] sm:min-h-[65px]"
            )}>
                {translation["widget.LetsGetStarted.description"]}
            </div>

            <div className={cn(
                "flex flex-col flex-wrap",
                "gap-[15px] sm:gap-[20px]",
                "pt-[15px] sm:pt-[20px] md:pt-[40px]",
                "pb-[20px] sm:pb-[30px] md:pb-[60px]",
                "md:flex-row md:items-center md:justify-between"
            )}>
                <div className={cn(
                    "flex flex-col flex-wrap sm:flex-row",
                    "gap-[15px] sm:gap-[20px] md:gap-[25px]"
                )}>
                    <Link to={"/study"} className="w-full sm:w-auto">
                        <Button
                            text={translation["widget.LetsGetStarted.buttons.learnWords"]}
                            variant="colored"
                            className="w-full sm:w-[180px]"
                        />
                    </Link>
                    <Link to={"/repeat-words"} className="w-full sm:w-auto">
                        <Button
                            text={translation["widget.LetsGetStarted.buttons.repeatWords"]}
                            variant="outlined"
                            className="w-full sm:w-[180px]"
                        />
                    </Link>
                </div>

                <div className={cn(
                    "flex flex-col sm:flex-row",
                    "gap-[15px] sm:gap-[20px]"
                )}>
                    <Button
                        text={translation["widget.LetsGetStarted.buttons.findOutMore"]}
                        variant="filled"
                        className="w-full sm:w-[181px]"
                        onClick={() => setOpen(true)}
                    />
                    {profile?.role === "ADMIN" && (
                        <Link to={NAVIGATION.ADMIN_WORD_SETS} className="w-full sm:w-auto">
                            <Button
                                text={translation["admin.entry.cta"]}
                                variant="filled"
                                className="w-full sm:w-auto sm:px-5 whitespace-nowrap"
                            />
                        </Link>
                    )}
                </div>
            </div>

            {(!isLoadedProfile || (profile && profile.lastDateTraining)) && (
                <div className={cn("text-[12px] sm:text-[14px] text-[#656565]")}>
                    {isLoaded && isLoadedProfile && profile && (
                        replacePlaceholders(translation["widget.LetsGetStarted.buttons.lastTraining"], {date: profile.lastDateTraining})
                    )}
                </div>
            )}

            <MoreDetails isOpen={isOpen} onClose={() => setOpen(false)}/>
        </article>
    );
});