import type {FC} from "react";
import {useProfile, useTranslate} from "@/shared/hooks";
import {Button} from "@/shared/ui";
import {CloseIcon} from "@/shared/icons";
import {apiService} from "@/shared/api";
import {NAVIGATION} from "@/const.ts";

interface IProps {
    onClose: () => void;
}

export const ConfirmDelete: FC<IProps> = ({ onClose }) => {
    const {translation} = useTranslate();
    const {profile} = useProfile();
    const handlerDelete = async () => {
        if (!profile) return;
        try {
            await apiService.profile.deleteProfile();
            location.href = NAVIGATION.LK;
        } catch (e: unknown) {
            console.error({e})
        } finally {
            onClose();
        }


    }
    return (
        <article
            className="w-[300px] sm:w-[440px] p-[40px] bg-[#1D1A1A] rounded-[20px] relative text-white top-0 right-0 flex flex-col gap-y-[10px]"
        >
            <div className="flex justify-between items-center mb-[30px]">
                <div>
                    <div className="text-white text-[20px] leading-[0.9]">
                        {translation["account.confirmDelete.title"] || "Удалить аккаунт?"}
                    </div>
                    <div className={"mt-[10px] text-[#7D7D7D]"}>
                        {translation["account.confirmDelete.description"] || "Это действие безвозвратно удалить Ваш аккаунт"}

                    </div>
                </div>

                <button
                    className="text-white cursor-pointer self-start"
                    onClick={onClose}
                >
                    <CloseIcon/>
                </button>
            </div>
            <ul className={"flex gap-x-[20px] gap-y-[10px] flex-wrap"}>
                <li><Button text={translation["account.confirmDelete.cancel"] || "Передумал"} onClick={handlerDelete} variant={"outlined"} /></li>
                <li><Button text={translation["account.confirmDelete.delete"] || "Удалить"} onClick={handlerDelete} variant={"colored"} /></li>
            </ul>
        </article>
    )
}