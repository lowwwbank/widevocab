import {motion} from "framer-motion";
import type {FC} from "react";

interface IProps {
    progress: number;
    width?: number;
}

export const LoadingIcon: FC<IProps> = (
    {progress, width = 454}
) => {
    return (
        <svg width={width} height="68" viewBox={`0 0 ${width} 68`} className="relative">
            <rect width="450" height="4" rx="2" fill="#3E3D3D" y="38"/>
            <motion.rect
                width={width}
                height="4"
                rx="2"
                fill="url(#gradient)"
                initial={{width: 0}}
                animate={{width: (progress / 100) * width + (29 - (progress / 100) * 29)}}
                transition={{duration: 0.5}}
                y="38"
            />
            <motion.foreignObject
                x={0}
                y={6}
                width="68"
                height="68"
                initial={{x: 0}}
                animate={{x: ((progress / 100) * width) - ((progress / 100) * 58)}}
                transition={{duration: 0.5}}
            >
                <img src="/rocket.png" alt="Rocket" className="w-[68px] h-[68px]"/>
            </motion.foreignObject>
            <defs>
                <linearGradient id="gradient" x1="0" y1="0" x2="1" y2="0">
                    <stop offset="0%" stopColor="#F96443"/>
                    <stop offset="100%" stopColor="#C1823B"/>
                </linearGradient>
            </defs>
        </svg>
    );
}