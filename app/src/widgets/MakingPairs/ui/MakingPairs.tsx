import {type FC} from "react";
import type {IStudyScreenMakePairs} from "@/entities/stores";

interface IScreenProps {
    props: IStudyScreenMakePairs;
}

export const MakingPairs: FC<IScreenProps> = () => {
    return (
        <div>
            MakingPairs
        </div>
    );
}