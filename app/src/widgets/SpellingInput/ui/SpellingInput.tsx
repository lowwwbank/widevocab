import {type FC} from "react";
import type {IStudyScreenSpellingInput} from "@/entities/stores";

interface IScreenProps {
    props: IStudyScreenSpellingInput;
}

export const SpellingInput: FC<IScreenProps> = () => {
    return (
        <div>
            SpellingInput
        </div>
    );
}