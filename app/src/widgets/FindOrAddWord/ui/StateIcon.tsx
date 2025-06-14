import type {FC, ReactNode} from "react";
import {AddIcon, CircleCheckBigIcon, CircleDotIcon} from "@/shared/icons";
import type {IWorldSearchState} from "@/entities/stores";

interface IProps {
    state: IWorldSearchState;
    onClickNew: () => void;
}

export const StateIcon: FC<IProps> = ({state, onClickNew}) => {
    const data: Record<IWorldSearchState, ReactNode> = {
        "new": (<AddIcon className={"text-[#F96443] cursor-pointer"} onClick={onClickNew}/>),
        "learned": (<CircleCheckBigIcon/>),
        "study": (<CircleDotIcon/>)
    }
    return data[state];
}