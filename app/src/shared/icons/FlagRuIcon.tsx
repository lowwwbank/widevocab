import type {FC, SVGAttributes} from "react";
import {cn} from "@heroui/react";

export const FlagRuIcon: FC<SVGAttributes<SVGElement>> = (
    {width = 20, height = 15, className, ...otherProps}
) => (
    <svg
        xmlns="http://www.w3.org/2000/svg"
        width={width}
        height={height}
        viewBox="0 0 20 15"
        className={cn("shrink-0 rounded-[2px]", className)}
        aria-hidden="true"
        {...otherProps}
    >
        <rect width="20" height="5" fill="#FFFFFF"/>
        <rect y="5" width="20" height="5" fill="#0039A6"/>
        <rect y="10" width="20" height="5" fill="#D52B1E"/>
    </svg>
);
