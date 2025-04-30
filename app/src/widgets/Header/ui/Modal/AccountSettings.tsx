import { type FC } from "react";
import {CloseIcon, PenIcon} from "@/shared/icons";

interface IProps {
    onClose: () => void;
}
export const AccountSettings: FC<IProps> = ({ onClose }) => {
    return (
        <article className="w-[440px] p-[40px] bg-[#1D1A1A] rounded-[20px] relative text-white top-0 right-0">
            <div className="flex justify-between items-center mb-[30px]">
                <span className="text-white text-[20px] leading-[0.9]">Настройки аккаунта</span>
                <button
                    className="text-white cursor-pointer"
                    onClick={onClose}
                >
                    <CloseIcon />
                </button>
            </div>

            <div className="flex flex-col items-center mb-[20px]">
                <div className="relative">
                    <div className="w-[100px] h-[100px] bg-[#9265A9] rounded-full flex items-center justify-center text-[43px] leading-[1.5]">
                        A
                    </div>
                    <div className="w-[35px] h-[35px] absolute bottom-0 right-0 bg-[#656565] rounded-full p-1 cursor-pointer flex justify-center items-center">
                        <PenIcon />
                    </div>
                </div>

                <div className="text-sm w-full text-gray-4 mb-[30px]">
                    <p><span className="text-white">Имя</span> &nbsp;&nbsp;&nbsp;&nbsp; Alexey</p>
                    <p><span className="text-white">Пароль</span> &nbsp;&nbsp;&nbsp; ******* </p>
                    <p><span className="text-white">E-mail</span> &nbsp;&nbsp;&nbsp; ALEXK@gmail.ru</p>
                    <p><span className="text-white">User ID</span> &nbsp;&nbsp;&nbsp; 55486516</p>
                </div>

                <div className="w-full flex flex-col gap-[8px] text-while">
                    <button className="border border-[#656565] rounded-[10px] py-[10px] hover:border-[#FF7F50] hover:text-[#FF7F50] cursor-pointer duration-100 transition-all active:scale-98">Изменить профиль</button>
                    <button className="border border-[#656565] rounded-[10px] py-[10px] hover:border-[#FF7F50] hover:text-[#FF7F50] cursor-pointer duration-100 transition-all active:scale-98">Выйти</button>
                    <button className="border border-[#656565] rounded-[10px] py-[10px] hover:border-[#FF7F50] hover:text-[#FF7F50] cursor-pointer duration-100 transition-all active:scale-98">Удалить аккаунт</button>
                </div>
            </div>
        </article>
    );
}