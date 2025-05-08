import type {FC} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {observer} from "mobx-react-lite";
import {CloseIcon, PenIcon} from "@/shared/icons";
import {useProfile, useTranslate} from "@/shared/hooks";

interface IProps {
    onClose: () => void;
    isOpen: boolean;
}

export const AccountSettings: FC<IProps> = observer(({isOpen, onClose}) => {
    const {isLoaded:isLoadedTranslation, translation} = useTranslate();
    const {isLoaded: isLoadedProfile, profile} = useProfile();
    return isLoadedTranslation && isLoadedProfile && (
        <AnimatePresence>
            {isOpen && (
                <motion.div
                    initial={{opacity: 0}}
                    animate={{opacity: 1}}
                    exit={{opacity: 0}}
                    className="absolute inset-0 z-50 bg-white/15 flex justify-center items-center"
                    onClick={onClose}
                >
                    <motion.div
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                        transition={{duration: 0.2}}
                        className="absolute top-[30px] right-[114px]"
                        onClick={(e) => e.stopPropagation()}
                    >
                        <article
                            className="w-[440px] p-[40px] bg-[#1D1A1A] rounded-[20px] relative text-white top-0 right-0">
                            <div className="flex justify-between items-center mb-[30px]">
                                <span className="text-white text-[20px] leading-[0.9]">
                                    {translation["account.setting"]}
                                </span>
                                <button
                                    className="text-white cursor-pointer"
                                    onClick={onClose}
                                >
                                    <CloseIcon/>
                                </button>
                            </div>

                            <div className="flex flex-col items-center mb-[20px]">
                                <div className="relative cursor-pointer">
                                    <div
                                        className="w-[100px] h-[100px] bg-[#9265A9] rounded-full flex items-center justify-center text-[43px] leading-[1.5]"
                                    >
                                        {profile?.avatarUrl
                                            ? (
                                                <img src={profile.avatarUrl} width={38} height={38} className={""}
                                                     alt={"profile photo"}/>)
                                            : (
                                                <div
                                                    className={"w-full h-full flex justify-center items-center text-white select-none"}
                                                >
                                                    {profile?.name[0] || ""}
                                                </div>
                                            )}
                                    </div>
                                    <div
                                        className="w-[35px] h-[35px] absolute bottom-0 right-0 bg-[#656565] rounded-full p-1 cursor-pointer flex justify-center items-center">
                                        <PenIcon/>
                                    </div>
                                </div>

                                <div className="text-sm w-full text-gray-4 mb-[30px]">
                                    <p>
                                        <span className="text-white">{translation["account.name"]}</span>
                                        &nbsp;&nbsp;&nbsp;&nbsp; {profile?.name}
                                    </p>
                                    <p>
                                        <span className="text-white">{translation["account.password"]}</span>
                                        &nbsp;&nbsp;&nbsp; *******
                                    </p>
                                    <p>
                                        <span className="text-white">{translation["account.email"]}</span>
                                        &nbsp;&nbsp;&nbsp; {profile?.email}
                                    </p>
                                    <p>
                                        <span className="text-white">{translation["account.userId"]}</span>
                                        &nbsp;&nbsp;&nbsp; {profile?.userId}
                                    </p>
                                </div>

                                <div className="w-full flex flex-col gap-[8px] text-while">
                                    <button
                                        className="border border-[#656565] rounded-[10px] py-[10px] hover:border-[#FF7F50] hover:text-[#FF7F50] cursor-pointer duration-100 transition-all active:scale-98"
                                    >
                                        {translation["account.edit"]}
                                    </button>
                                    <button
                                        className="border border-[#656565] rounded-[10px] py-[10px] hover:border-[#FF7F50] hover:text-[#FF7F50] cursor-pointer duration-100 transition-all active:scale-98"
                                    >
                                        {translation["account.exit"]}
                                    </button>
                                    <button
                                        className="border border-[#656565] rounded-[10px] py-[10px] hover:border-[#FF7F50] hover:text-[#FF7F50] cursor-pointer duration-100 transition-all active:scale-98"
                                    >
                                        {translation["account.delete"]}
                                    </button>
                                </div>
                            </div>
                        </article>
                    </motion.div>

                </motion.div>
            )}
        </AnimatePresence>
    );
});