import type {FC} from "react";
import {motion} from "framer-motion";

interface IProps {
    bars: number[];
    activeIndex: number;
}

export const AudioBar: FC<IProps> = ({bars, activeIndex}) => (
    bars.map((scale, i) => (
        <motion.div
            key={i}
            className="w-[6px] rounded"
            animate={{
                scaleY: scale,
                backgroundColor: i <= activeIndex ? "#F1F1F1" : "#515151",
            }}
            transition={{duration: 0.1}}
            style={{originY: 0.5, height: "20px"}}
        />
    ))
);