import {type FC} from 'react';

interface ProgressBarProps {
    current: number;
    total: number;
}

export const ProgressBar: FC<ProgressBarProps> = ({current, total}) => {
    const progress = (current / total) * 100;

    return (
        <div className="mx-auto w-full h-[10px] rounded-full bg-[#3e3d3d] relative">
            <div
                className="h-full bg-[#43a047] rounded-full absolute left-0 top-0 transition-all"
                style={{width: `${progress}%`}}
            />
        </div>
    );
};