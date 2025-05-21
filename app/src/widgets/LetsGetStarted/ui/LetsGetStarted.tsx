import {useState} from "react";
import {observer} from "mobx-react-lite";
import {Button} from "@/shared/ui"
import {useProfile, useTranslate} from "@/shared/hooks";
import {replacePlaceholders} from "@/shared/utils/template";
import {MoreDetails} from "./Modal";
import {Link} from "react-router-dom";

export const LetsGetStarted = observer(() => {
    const [isOpen, setOpen] = useState<boolean>(false);
    const {translation, isLoaded} = useTranslate();
    const {profile, isLoaded: isLoadedProfile} = useProfile();
    return (
        <article
            className={"rounded-[20px] w-3/5 bg-[#292929] min-h-[262px] text-white p-[25px] pr-[25px] md:pr-[45px]"}
        >
            <div className={"text-[25px] md:text-[30px]"}>
                {translation["widget.LetsGetStarted.title"] }
            </div>
            <div className="text-[13px] md:text-[16px] text-gray-2 pt-[10px] md:pt-[15px] min-h-[65px]">
                {translation["widget.LetsGetStarted.description"]}
            </div>
            <div
                className='flex flex-col max-lg:gap-[20px] lg:flex-row lg:items-center lg:justify-between pt-[20px] md:pt-[40px] pb-[30px] md:pb-[60px]'>
                <div className='flex flex-col md:flex-row gap-[20px] md:gap-[25px]'>
                <Link to={"/study"}>
                    <Button text={translation["widget.LetsGetStarted.buttons.learnWords"]} variant="colored"/>
                </Link>
                <Link to={"/repeat-words"}>
                    <Button text={translation["widget.LetsGetStarted.buttons.repeatWords"]} variant="outlined" className={"w-[180px]"}/>
                </Link>
                </div>
                <Button text={translation["widget.LetsGetStarted.buttons.findOutMore"]} className={"w-[181px]"} variant="filled" onClick={() => setOpen(true)}/>
            </div>
            {(!isLoadedProfile || (profile && profile.lastDateTraining)) && (
                <div className='text-[14px] text-[#656565]'>
                    {isLoaded && isLoadedProfile && profile && (
                        replacePlaceholders(translation["widget.LetsGetStarted.buttons.lastTraining"], {date: profile.lastDateTraining})
                    )}
                </div>
            )}
            <MoreDetails isOpen={isOpen} onClose={() => setOpen(false)}/>
        </article>
    );
});