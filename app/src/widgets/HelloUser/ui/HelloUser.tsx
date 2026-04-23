import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {useProfile} from "@/shared/hooks";

export const HelloUser = observer(() => {
    const {profile, isLoaded: isLoadedProfile} = useProfile();

    return (
        <article className="w-full">
            <div className={cn(
                "container overflow-hidden",
                "h-[180px] xs:h-[200px] sm:h-[220px] md:h-[245px]"
            )}>
                <div className={cn(
                    "w-full bg-[url('/bg-helloUser.png')] rounded-[12px] md:rounded-[20px] pl-[20px] bg-cover bg-center xs:pl-[25px] sm:pl-[50px]",
                    "h-[180px] xs:h-[200px] sm:h-[220px] md:h-[245px] pt-[40px] xs:pt-[50px] sm:pt-[75px] md:pt-[100px]",
                    "pb-[20px] xs:pb-[25px] sm:pb-[50px]"
                )}>
                    <h1 className={cn(
                        "text-white font-medium",
                        "text-[32px] xs:text-[40px] sm:text-[50px] md:text-[60px]",
                        "leading-[32px] xs:leading-[40px] sm:leading-[50px] md:leading-[60px]"
                    )}>
                        {isLoadedProfile && `Hello, ${profile?.name || "Friend"}`}
                    </h1>
                    <p className={cn(
                        "text-gray-2",
                        "text-[20px] xs:text-[24px] sm:text-[30px] md:text-[38px]",
                        "leading-[20px] xs:leading-[24px] sm:leading-[30px] md:leading-[38px]",
                        "mt-1 xs:mt-2"
                    )}>
                        How are you doing today?
                    </p>
                </div>
            </div>
        </article>
    );
});