import {useState} from "react";
import {observer} from "mobx-react-lite";
import {Skeleton} from "@heroui/react";
import {Button} from "@/shared/ui"
import {useProfile, useTranslate} from "@/shared/hooks";
import {replacePlaceholders} from "@/shared/utils/template";
import {MoreDetails} from "./Modal";

export const LetsGetStarted = observer(() => {
    const [isOpen, setOpen] = useState<boolean>(false);
    const {translation, isLoaded} = useTranslate();
    const {profile, isLoaded: isLoadedProfile} = useProfile();
    return (
        <article
            className={"rounded-[20px] w-3/5 bg-[#292929] min-h-[262px] text-white p-[25px] pr-[25px] md:pr-[45px]"}
        >

            <div className={"text-[25px] md:text-[30px]"}>
                {isLoaded ? translation["widget.LetsGetStarted.title"] : (
                    <Skeleton isLoaded={isLoaded} className={"h-[40px] w-4/5 bg-[#3F3F3F] rounded-[20px]"}/>
                )}
            </div>
            <div className="text-[13px] md:text-[16px] text-gray-2 pt-[10px] md:pt-[15px] min-h-[65px]">
                {isLoaded ? translation["widget.LetsGetStarted.description"] : (
                    <Skeleton isLoaded={isLoaded} className={"h-[65px] w-full bg-[#3F3F3F] rounded-[20px]"}/>
                )}
            </div>
            <div
                className='flex flex-col max-lg:gap-[20px] lg:flex-row lg:items-center lg:justify-between pt-[20px] md:pt-[40px] pb-[30px] md:pb-[60px]'>
                <div className='flex flex-col md:flex-row gap-[20px] md:gap-[25px]'>
                    {isLoaded
                        ? (<Button text={translation["widget.LetsGetStarted.buttons.learnWords"]} variant="colored"/>)
                        : (<Skeleton isLoaded={isLoaded} className={"h-[39px] w-[170px] bg-[#3F3F3F] rounded-[10px]"}/>)
                    }

                    {isLoaded
                        ? (<Button text={translation["widget.LetsGetStarted.buttons.repeatWords"]} variant="outlined"/>)
                        : (<Skeleton isLoaded={isLoaded} className={"h-[39px] w-[170px] bg-[#3F3F3F] rounded-[10px]"}/>)
                    }
                </div>
                {isLoaded
                    ? (<Button text={translation["widget.LetsGetStarted.buttons.findOutMore"]} variant="filled" onClick={() => setOpen(true)}/>)
                    : (<Skeleton isLoaded={isLoaded} className={"h-[39px] w-[170px] bg-[#3F3F3F] rounded-[10px]"}/>)
                }
            </div>
            {(!isLoadedProfile || (profile && profile.lastDateTraining)) && (
                <div className='text-[14px] text-[#656565]'>
                    {isLoaded && isLoadedProfile && profile
                        ? (replacePlaceholders(translation["widget.LetsGetStarted.buttons.lastTraining"], {date: profile.lastDateTraining}))
                        : (<Skeleton isLoaded={isLoaded && isLoadedProfile} className={"h-[21px] w-full bg-[#3F3F3F] rounded-[10px]"}/>)
                    }
                </div>
            )}
            <MoreDetails isOpen={isOpen} onClose={() => setOpen(false)}/>
        </article>
    )
});