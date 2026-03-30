import {useEffect, useState} from "react";
import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {useProfile} from "@/shared/hooks";
import {AccountSettings} from "./Modal";

export const Account = observer(() => {
    const [isOpen, setIsOpen] = useState(false);
    const {isLoaded: isLoadedProfile, profile} = useProfile();
    useEffect(() => {
        document.body.style.overflow = (isOpen ? "hidden" : "auto");
        return () => {
            document.body.style.overflow = "auto";
        };
    }, [isOpen]);
    return (
        <>
            <article
                onClick={() => setIsOpen(true)}
                className={cn(
                    "relative rounded-[10px] w-8 h-8 sm:w-[38px] sm:h-[38px] cursor-pointer overflow-hidden opacity-100 transition-opacity duration-300",
                    (isOpen ? "opacity-0" : "bg-[#3E3D3D]")
                )}
            >
                {
                    profile?.avatarUrl
                        ? (
                            <img src={profile.avatarUrl} className={"w-full h-full object-cover"} alt={"profile photo"}/>)
                        : (
                            <div
                                className={"w-full h-full text-[18px] flex justify-center items-center text-white select-none"}
                            >
                                {profile?.name?.[0] || ""}
                            </div>
                        )
                }

            </article>
            {isLoadedProfile && (
                <AccountSettings isOpen={isOpen} onClose={() => setIsOpen(false)}/>
            )}
        </>
    );
});