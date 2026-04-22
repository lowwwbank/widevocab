import type {FC, ReactNode} from "react";
import {AddIcon, CircleCheckBigIcon, CircleDotIcon} from "@/shared/icons";
import {Spinner} from "@/shared/ui";
import type {IWorldSearchState} from "@/entities/stores";

interface IProps {
    state: IWorldSearchState;
    onClickNew: () => void;
    isLoading?: boolean;
}

export const StateIcon: FC<IProps> = ({state, onClickNew, isLoading}) => {
    if (state === "new" && isLoading) {
        return <Spinner className="text-[#F96443]" size={19}/>;
    }
    const data: Record<IWorldSearchState, ReactNode> = {
        "new": (<AddIcon className={"text-[#F96443] cursor-pointer"} onClick={onClickNew}/>),
        "learned": (<CircleCheckBigIcon/>),
        "study": (<CircleDotIcon/>)
    }
    return data[state];
}
