import type {FC} from "react";
import {cn} from "@heroui/react";


interface IProps {
    char: string;
    isError: boolean;
    isFilled: boolean;
}

export const LetterBox: FC<IProps> = ({char, isError, isFilled}) => {
    return (
        <div
            className={cn(
                "w-[44px] h-[44px] sm:w-[48px] sm:h-[48px] flex items-center justify-center rounded-[10px] text-2xl font-medium text-white border-2 transition-all duration-300",
                "border-[#656565]",
                (isError
                        ? "bg-[#FF6F61] border-[#FF6F61] animate-gentleShake"
                        : (isFilled
                            ? "bg-[#43A047] border-[#43A047] scale-[1.05]"
                            : "bg-[#3f3f3f]")
                )
            )}
            style={{
                transition: "all 0.3s ease",
                ...(isFilled && {animation: "popIn 0.2s ease"})
            }}
        >
            {char}
        </div>
    );
}