import {useEffect, useState} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {AccountSettings} from "./Modal";
import {cn} from "@heroui/react";

export const Account = () => {
    const [isOpen, setIsOpen] = useState(false);
    useEffect(() => {
        if (isOpen) {
            document.body.style.overflow = 'hidden';
        } else {
            document.body.style.overflow = 'auto';
        }
        return () => {
            document.body.style.overflow = 'auto';
        };
    }, [isOpen]);
    return (
        <>
            <article
                onClick={() => setIsOpen(true)}
                className={cn(
                    "relative rounded-[10px] w-[38px] h-[38px] cursor-pointer",
                    isOpen ? "bg-trans" : "bg-[#3E3D3D]"
                )}
            >
                <div
                    className={
                        "w-full h-full text-[18px] flex justify-center items-center text-white select-none"
                    }
                >
                    A
                </div>
            </article>

            <AnimatePresence>
                {isOpen && (
                    <motion.div
                        initial={{opacity: 0}}
                        animate={{opacity: 1}}
                        exit={{opacity: 0}}
                        className="absolute inset-0 z-50 bg-white/15 flex justify-center items-center"
                        onClick={() => setIsOpen(false)}
                    >
                        <motion.div
                            initial={{opacity: 0, scale: 0.95}}
                            animate={{opacity: 1, scale: 1}}
                            exit={{opacity: 0, scale: 0.95}}
                            transition={{duration: 0.2}}
                            className="absolute top-[30px] right-[114px]"
                            onClick={(e) => e.stopPropagation()}
                        >
                            <AccountSettings onClose={() => setIsOpen(false)}/>
                        </motion.div>

                    </motion.div>
                )}
            </AnimatePresence>
        </>
    );
};