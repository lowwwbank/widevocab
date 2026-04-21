import type {FC, ReactNode} from "react";

interface IProps {
    flag: ReactNode;
    text: string;
}

export const LangOption: FC<IProps> = ({flag, text}) => (
    <span className="inline-flex items-center gap-2">
        {flag}
        {text}
    </span>
);
