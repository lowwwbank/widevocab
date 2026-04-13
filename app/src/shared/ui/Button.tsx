import type {ButtonHTMLAttributes, FC} from "react";
import {cn} from "@heroui/react";

interface IProps extends  ButtonHTMLAttributes<HTMLButtonElement> {
    text: string;
    variant?: "colored" | "outlined" | "filled";
};

export const Button: FC<IProps> = (
    {text, variant = "filled", className, ...otherProps}
) => {
    const baseClasses = "px-[14px] py-[10px] flex items-center justify-center rounded-[10px] text-[14px] sm:text-[16px] transition-all duration-300 w-full h-[44px] sm:h-[39px] disabled:opacity-50 disabled:cursor-not-allowed";
    const variantClasses = ({
        colored: "bg-[#F96443] text-white hover:bg-[#ff7f50] cursor-pointer",
        outlined: "border border-white text-white hover:border-[#ff7f50] hover:text-[#ff7f50] cursor-pointer",
        filled: "bg-[#656565] text-white hover:bg-[#7C7C7C] cursor-pointer"
    });
    return (
        <button
            className={cn(baseClasses, variantClasses[variant], className)}
            {...otherProps}
        >
            {text}
        </button>
    );
};
