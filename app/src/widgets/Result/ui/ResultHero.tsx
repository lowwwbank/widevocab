import type {FC} from "react";
import type {ResultStateKey} from "@/entities/stores";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    resultState: ResultStateKey;
}

export const ResultHero: FC<IProps> = ({resultState}) => {
    const {translation} = useTranslate();
    const title = translation[`widget.Result.state.${resultState}.title`];
    const subtitle = translation[`widget.Result.state.${resultState}.subtitle`];
    return (
        <div className="flex flex-col items-center text-center gap-3 sm:gap-3.5">
            <img
                src="/like.png"
                alt=""
                className="object-contain w-[82px] h-[82px] sm:w-[104px] sm:h-[104px]"
            />
            <div className="flex flex-col gap-y-[6px]">
                <h2 className="m-0 text-[24px] sm:text-[30px] leading-[0.95] font-medium">{title}</h2>
                <p className="m-0 text-[16px] sm:text-[20px] leading-[1.15] text-[#E4E4E4]">{subtitle}</p>
            </div>
        </div>
    );
};
