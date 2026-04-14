import { motion } from "framer-motion";

export const CircularProgress = ({ percentage, isGoalReached = false }: { percentage: number; isGoalReached?: boolean }) => {
    const radius = 45;
    const stroke = 10;
    const normalizedRadius = radius - stroke / 2;
    const circumference = 2 * Math.PI * normalizedRadius;
    const strokeDashoffset = circumference - (percentage / 100) * circumference;

    return (
        <div className="w-[100px] h-[100px] relative">
            <svg
                width="100"
                height="100"
            >
                <defs>
                    <linearGradient id="gradient" x1="0" y1="1" x2="1" y2="0">
                        <stop offset="0%" stopColor="#43A047" />
                        <stop offset="85%" stopColor="#3F5640" />
                        <stop offset="94%" stopColor="#3E3D3D" />
                    </linearGradient>
                    <linearGradient id="gradient-complete" x1="0" y1="1" x2="1" y2="0">
                        <stop offset="0%" stopColor="#43A047" />
                        <stop offset="100%" stopColor="#66BB6A" />
                    </linearGradient>
                </defs>

                <circle
                    stroke="#2e2e2e"
                    fill="transparent"
                    strokeWidth={stroke}
                    r={normalizedRadius}
                    cx="50"
                    cy="50"
                />

                <motion.circle
                    stroke={isGoalReached ? "url(#gradient-complete)" : "url(#gradient)"}
                    fill="transparent"
                    strokeWidth={stroke}
                    strokeLinecap="round"
                    r={normalizedRadius}
                    cx="50"
                    cy="50"
                    strokeDasharray={circumference}
                    strokeDashoffset={circumference}
                    animate={{ strokeDashoffset }}
                    transition={{ duration: 1 }}
                />
            </svg>

            <motion.div
                className="absolute inset-0 flex items-center justify-center text-white font-semibold"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ duration: 0.5 }}
            >
                <span className={isGoalReached ? "text-[#43A047]" : "text-white"}>
                    {percentage}%
                </span>
            </motion.div>
        </div>
    );
};