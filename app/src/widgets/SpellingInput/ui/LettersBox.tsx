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
                "w-12 h-12 flex items-center justify-center rounded-lg text-2xl font-medium text-white uppercase border-2 transition-all duration-300",
                "border-[#5a5a5a]",
                (isError
                        ? "bg-[#FF6F61] border-[#FF6F61] animate-gentleShake"
                        : (isFilled
                            ? "bg-[#43A047]/90 border-[#43A047] scale-[1.05]"
                            : "bg-[#3f3f3f]/80")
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