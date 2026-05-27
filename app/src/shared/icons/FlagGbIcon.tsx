import {type FC, type SVGAttributes, useId} from "react";
import {cn} from "@heroui/react";

export const FlagGbIcon: FC<SVGAttributes<SVGElement>> = (
    {width = 20, height = 15, className, ...otherProps}
) => {
    const outerClipId = useId();
    const innerClipId = useId();
    return (
        <svg
            xmlns="http://www.w3.org/2000/svg"
            width={width}
            height={height}
            viewBox="0 0 60 30"
            className={cn("shrink-0 rounded-[2px]", className)}
            aria-hidden="true"
            {...otherProps}
        >
            <clipPath id={outerClipId}>
                <path d="M0,0 v30 h60 v-30 z"/>
            </clipPath>
            <clipPath id={innerClipId}>
                <path d="M30,15 h30 v15 z v15 h-30 z h-30 v-15 z v-15 h30 z"/>
            </clipPath>
            <g clipPath={`url(#${outerClipId})`}>
                <path d="M0,0 v30 h60 v-30 z" fill="#012169"/>
                <path d="M0,0 L60,30 M60,0 L0,30" stroke="#FFFFFF" strokeWidth="6"/>
                <path
                    d="M0,0 L60,30 M60,0 L0,30"
                    clipPath={`url(#${innerClipId})`}
                    stroke="#C8102E"
                    strokeWidth="4"
                />
                <path d="M30,0 v30 M0,15 h60" stroke="#FFFFFF" strokeWidth="10"/>
                <path d="M30,0 v30 M0,15 h60" stroke="#C8102E" strokeWidth="6"/>
            </g>
        </svg>
    );
};
