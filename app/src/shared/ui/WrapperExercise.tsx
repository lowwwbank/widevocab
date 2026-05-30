import type {FC, ReactNode} from "react";

interface IProps {
    children: ReactNode;
}

export const WrapperExercise:FC<IProps> = ({children}) => {
    return (
        <div className={"relative w-full bg-[#292929] rounded-[12px] sm:rounded-[20px] min-h-[680px] md:min-h-[700px] flex flex-col"}>
            {children}
        </div>
    );
};