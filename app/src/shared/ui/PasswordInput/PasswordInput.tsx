import {type FC, type InputHTMLAttributes, useState} from "react";
import {cn} from "@heroui/react";
import {EyeIcon, EyeOffIcon} from "@/shared/icons";

type IProps = Omit<InputHTMLAttributes<HTMLInputElement>, "type">;

export const PasswordInput: FC<IProps> = ({className, ...otherProps}) => {
    const [show, setShow] = useState(false);

    return (
        <div className="relative w-full">
            <input
                type={show ? "text" : "password"}
                className={cn(
                    "w-full px-2.5 py-2 sm:py-2.5 pr-10 rounded-[10px] border border-[#656565] bg-transparent text-[14px] sm:text-base outline-none",
                    className
                )}
                {...otherProps}
            />
            <button
                type="button"
                tabIndex={-1}
                onClick={() => setShow(v => !v)}
                className="absolute right-2.5 top-1/2 -translate-y-1/2 text-[#A5A5A5] hover:text-white transition-colors outline-none focus:outline-none"
            >
                {show ? <EyeOffIcon/> : <EyeIcon/>}
            </button>
        </div>
    );
};
