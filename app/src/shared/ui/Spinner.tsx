import {type FC} from "react";
import {cn} from "@heroui/react";

interface IProps {
    size?: number;
    className?: string;
}

export const Spinner: FC<IProps> = ({size = 19, className}) => (
    <svg
        width={size}
        height={size}
        viewBox="0 0 24 24"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        className={cn("animate-spin shrink-0", className)}
        role="status"
        aria-label="Loading"
    >
        <circle
            cx="12"
            cy="12"
            r="10"
            stroke="currentColor"
            strokeOpacity="0.25"
            strokeWidth="2"
        />
        <path
            d="M22 12a10 10 0 0 1-10 10"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
        />
    </svg>
);
