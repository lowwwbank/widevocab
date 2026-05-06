import type {FC, ReactNode} from "react";

interface IProps {
    children: ReactNode;
}

export const WrapperExercise:FC<IProps> = ({children}) => {
    return (
        <div className={"relative w-full bg-[#292929] rounded-[12px] sm:rounded-[20px] min-h-[560px] sm:min-h-[620px] md:min-h-[680px] flex flex-col"}>
            {children}
        </div>
    );
};