import type {FC, SVGAttributes} from "react";

interface IProps extends SVGAttributes<SVGElement> {
    size?: number;
}


export const MoveLeftIcon: FC<IProps> = (
    {width, height, size, ...otherProps}
) => {
    return (
        <svg xmlns="http://www.w3.org/2000/svg"
             width={size || width || 24}
             height={size || height || 24}
             viewBox="0 0 24 24"
             fill="none"
             stroke="currentColor"
             strokeWidth="2"
             strokeLinecap="round"
             strokeLinejoin="round"
             className='shrink-0'
             {...otherProps}
        >
            <path d="M6 8L2 12L6 16"/>
            <path d="M2 12H22"/>
        </svg>
    );
}