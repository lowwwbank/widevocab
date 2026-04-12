import type {FC, ReactNode} from "react";

interface IProps {
    children: ReactNode;
}

export const WrapperExercise:FC<IProps> = ({children}) => {
    return (
        <div className={"relative container w-full bg-[#292929] rounded-[12px] sm:rounded-[20px] min-h-[200px]"}>
            {children}
        </div>
    );
};