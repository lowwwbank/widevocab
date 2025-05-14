import {type FC} from 'react';
import {cn} from '@heroui/react';

interface ProgressBarProps {
    current: number;
    total: number;
    isError?: boolean;
}

export const ProgressBar: FC<ProgressBarProps> = ({current, total, isError}) => {
    const progress = (current / total) * 100;

    return (
        <div className="mx-auto w-full h-[10px] rounded-full bg-[#3e3d3d] relative">
            <div
                className={cn("h-full rounded-full absolute left-0 top-0 transition-all", {
                    "bg-[#FF6F61]": isError,
                    "bg-[#43a047] ": !isError
                })}
                style={{width: `${progress}%`}}
            />
        </div>
    );
};