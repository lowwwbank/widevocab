import {type FC, useEffect} from "react";
import {motion, AnimatePresence} from "framer-motion";
import {CheckIcon, CircleDotIcon, CloseIcon, RefreshIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";

type ModalProps = {
    isOpen: boolean;
    onClose: () => void;
};

export const MoreDetails: FC<ModalProps> = ({isOpen, onClose}) => {
    const {translation} = useTranslate();

    useEffect(() => {
        document.body.style.overflow =  (isOpen? "hidden": "auto");
        return () => {
            document.body.style.overflow = "auto";
        };
    }, [isOpen]);
    return (
        <AnimatePresence>
            {isOpen && (
                <>
                    <motion.div
                        className="fixed inset-0 bg-white/15 z-40"
                        initial={{opacity: 0}}
                        animate={{opacity: 1}}
                        exit={{opacity: 0}}
                        onClick={onClose}
                    />
                    <motion.div
                        className="fixed top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2 shadow-xl z-40 rounded-[12px] sm:rounded-xl bg-[#1D1A1A] w-[calc(100%-32px)] sm:w-[532px] max-h-[80dvh] sm:max-h-[457px] p-4 sm:p-[30px] overflow-hidden"
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                    >
                        <div className="w-full flex justify-end mb-[8px]">
                            <button
                                onClick={onClose}
                                className="ml-auto text-[#D1D1D1] cursor-pointer"
                            >
                                <CloseIcon/>
                            </button>
                        </div>
                        <div className="relative scrollbar px-2 sm:px-[30px] h-full w-full overflow-y-auto max-h-[calc(80dvh-80px)] sm:max-h-[378px]">
                            <div className="w-full">
                                <h2 className="text-[18px] text-white text-center">{translation["widget.MoreDetails.title"]}</h2>
                                <p className="text-[14px] pt-[15px]">
                                    {translation["widget.MoreDetails.description.beforeHighlight"]} <span className="text-green">{translation["widget.MoreDetails.description.highlight"]}</span>{" "}
                                    {translation["widget.MoreDetails.description.afterHighlight"]}
                                </p>
                                <div className="text-center text-[18px] text-white pt-[30px]">
                                    {translation["widget.MoreDetails.howItWorks"]}
                                </div>
                                <img src="/image-how-organized.png" loading="lazy" alt={translation["widget.MoreDetails.howItWorks"]}
                                     className="pt-[20px]"/>
                                <div className="flex flex-row items-center justify-center gap-[10px] sm:gap-[20px] pt-[10px]">
                                    {[
                                        translation["widget.MoreDetails.tooltip.first"],
                                        translation["widget.MoreDetails.tooltip.next"]
                                    ].map((text, index) => (
                                        <div key={index} className="relative w-[130px] sm:w-[156px] h-[63px]">
                                            <div className="w-0 h-0
                                                border-l-[12px] border-l-transparent
                                                border-r-[12px] border-r-transparent
                                                border-b-[20px] border-b-[#656565] absolute left-[15px] -top-[10px]"/>
                                            <div
                                                className="rounded-[20px] py-[10px] px-[8px] bg-[#656565] text-[12px] leading-[14px]">
                                                {text}
                                            </div>
                                        </div>
                                    ))}
                                </div>
                                <div className="text-[14px] text-[#D1D1D1] pt-[50px] sm:pt-[20px]">
                                    {translation["widget.MoreDetails.systemDescription"]}
                                </div>
                                <div>
                                    <p className="text-[18px] text-white text-center pt-[30px]">{translation["widget.MoreDetails.trackProgress"]}</p>
                                </div>
                                <div className="text-[14px] text-[#D1D1D1] pt-[20px]">
                                    {translation["widget.MoreDetails.statusDescription"]}
                                </div>
                                {[
                                    {
                                        icon: <CheckIcon size={13} color={"#43A047"}/>,
                                        text: translation["widget.MoreDetails.status.check"],
                                    },
                                    {
                                        icon: <RefreshIcon size={13} color={"#43A047"}/>,
                                        text: translation["widget.MoreDetails.status.refresh"],
                                    },
                                    {
                                        icon: <CircleDotIcon size={13} color={"#43A047"}/>,
                                        text: translation["widget.MoreDetails.status.dot"],
                                    },
                                ].map((item, index) => (
                                    <div key={index} className="flex flex-row gap-[10px] items-start pt-[20px]">
                                        {item.icon}
                                        <div className="text-[14px] text-[#D1D1D1]">{item.text}</div>
                                    </div>
                                ))}
                            </div>
                        </div>
                    </motion.div>
                </>
            )}
        </AnimatePresence>
    );
};
