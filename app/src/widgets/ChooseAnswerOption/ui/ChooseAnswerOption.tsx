import {type FC} from "react";
import type {IStudyScreenChooseAnswer} from "@/entities/stores";

interface IScreenProps {
    props: IStudyScreenChooseAnswer;
}

export const ChooseAnswerOption: FC<IScreenProps> = () => {
    return (
        <div>
            ChooseAnswerOption
        </div>
    );
}