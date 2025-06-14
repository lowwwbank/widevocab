import {type FC, useState} from "react";
import {AnimatePresence, motion} from "framer-motion";
import {observer} from "mobx-react-lite";
import {useProfile, useTranslate} from "@/shared/hooks";
import {ProfileInfo} from "./ProfileInfo";
import {ConfirmDelete} from "./ConfirmDelete";
import {apiService} from "@/shared/api";
import {NAVIGATION} from "@/const";
import {EditAccount} from "./EditAccount";

interface IProps {
    onClose: () => void;
    isOpen: boolean;
}

export const AccountSettings: FC<IProps> = observer(({isOpen, onClose}) => {
    const {isLoaded: isLoadedTranslation} = useTranslate();
    const {isLoaded: isLoadedProfile} = useProfile();
    const [confirmDelete, setConfirmDelete] = useState(false);
    const [isEdit, setIsEdit] = useState(false);

    const handlerBack = () => {
        setConfirmDelete(false);
        setIsEdit(false);
    }
    const handlerClose = () => {
        handlerBack();
        onClose();
    }

    const handlerDeleteAccount = () => {
        setConfirmDelete(true);
    }
    const handlerExitAccount = async () => {

        try {
            await apiService.profile.exitProfile();
        } catch (e: unknown) {
            console.error("Error exit from profile: ", {e})
        } finally {
            location.href = NAVIGATION.LK;
        }

    }
    const handlerEditAccount = () => {
        setIsEdit(true);
    }
    let content = (
        <ProfileInfo
            handlerEditAccount={handlerEditAccount}
            handlerExitAccount={handlerExitAccount}
            handlerDeleteAccount={handlerDeleteAccount}
            onClose={handlerClose}
        />
    );
    if (confirmDelete) {
        content = (
            <ConfirmDelete
                onClose={handlerBack}
            />
        );
    }
    if (isEdit){
        content = (
            <EditAccount onClose={handlerBack}/>
        );
    }
    return (
        isLoadedTranslation
        && isLoadedProfile
        && (
            <AnimatePresence>
                {isOpen && (
                    <motion.div
                        initial={{opacity: 0}}
                        animate={{opacity: 1}}
                        exit={{opacity: 0}}
                        className="absolute inset-0 z-50 bg-white/15 flex justify-center items-center"
                        onClick={handlerClose}
                    >
                        <motion.div
                            initial={{opacity: 0, scale: 0.95}}
                            animate={{opacity: 1, scale: 1}}
                            exit={{opacity: 0, scale: 0.95}}
                            transition={{duration: 0.2}}
                            className="absolute top-1/2 sm:top-[65%] right-1/2 translate-x-1/2 -translate-y-[50%] sm:-translate-y-[80%]"
                            onClick={(e) => e.stopPropagation()}
                        >
                            {content}
                        </motion.div>
                    </motion.div>
                )}
            </AnimatePresence>
        )
    );
});