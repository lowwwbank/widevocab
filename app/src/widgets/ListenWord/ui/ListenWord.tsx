import {type FC} from "react";
import type {IStudyScreenListenWord} from "@/entities/stores";

interface IScreenProps {
    props: IStudyScreenListenWord;
}

export const ListenWord: FC<IScreenProps> = () => {
    return (
        <div>
            ListenWord
        </div>
    )
}