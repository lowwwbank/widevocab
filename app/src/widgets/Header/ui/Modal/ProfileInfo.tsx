import {CloseIcon} from "@/shared/icons";
import {Button} from "@/shared/ui";
import type {FC} from "react";
import {useProfile, useTranslate} from "@/shared/hooks";
import {observer} from "mobx-react-lite";

interface IProps {
    handlerEditAccount: () => void;
    handlerExitAccount: () => void;
    handlerDeleteAccount: () => void;
    onClose: () => void;
}

export const ProfileInfo: FC<IProps> = observer((
    {
        onClose,
        handlerEditAccount,
        handlerDeleteAccount,
        handlerExitAccount
    }
) => {
    const {translation} = useTranslate();
    const {profile} = useProfile();
    return (
        <article
            className="w-full sm:w-[440px] p-5 sm:p-[40px] bg-[#1D1A1A] rounded-[12px] sm:rounded-[20px] relative text-white">
            <div className="flex gap-[20px] justify-between items-center mb-[30px]">
                <div className="text-white text-[20px] leading-[0.9] whitespace-nowrap">
                    {translation["account.setting"]}
                </div>
                <button
                    className="text-white cursor-pointer"
                    onClick={onClose}
                >
                    <CloseIcon/>
                </button>
            </div>

            <div className="flex flex-col items-center mb-[20px]">
                <div className="relative">
                    <div
                        className="w-[100px] h-[100px] bg-[#9265A9] rounded-full overflow-hidden flex items-center justify-center text-[43px] leading-[1.5]"
                    >
                        {profile?.avatarUrl
                            ? (
                                <img
                                    src={profile.avatarUrl}
                                    className={"w-full h-full object-cover"}
                                    alt={"profile photo"}
                                />
                            )
                            : (
                                <div
                                    className={"w-full h-full flex justify-center items-center text-white select-none"}
                                >
                                    {profile?.name?.[0] || ""}
                                </div>
                            )}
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
                    <Button
                        text={translation["account.edit"]}
                        variant={"outlined"}
                        className={"w-full"}
                        onClick={handlerEditAccount}
                    />
                    <Button
                        text={translation["account.exit"]}
                        variant={"outlined"}
                        className={"w-full"}
                        onClick={handlerExitAccount}
                    />
                    <Button
                        text={translation["account.delete"]}
                        variant={"outlined"}
                        className={"w-full"}
                        onClick={handlerDeleteAccount}
                    />
                </div>
            </div>
        </article>
    )
});