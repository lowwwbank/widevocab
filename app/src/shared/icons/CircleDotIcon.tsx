import type {FC, SVGAttributes} from "react";

interface IProps extends SVGAttributes<SVGElement> {
    size?: number;
}

export const CircleDotIcon: FC<IProps> = (
    {width, height, size, ...otherProps}
) => (
    <svg
        xmlns="http://www.w3.org/2000/svg"
        width={size || width || 18}
        height={size || height || 19}
        viewBox="0 0 18 19"
        fill="none"
        className="shrink-0"
        {...otherProps}
    >
        <path
            d="M9 17.5C13.4183 17.5 17 13.9183 17 9.5C17 5.08172 13.4183 1.5 9 1.5C4.58172 1.5 1 5.08172 1 9.5C1 13.9183 4.58172 17.5 9 17.5Z"
            stroke="#656565"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
        <path
            d="M9 10.3C9.44183 10.3 9.8 9.94183 9.8 9.5C9.8 9.05817 9.44183 8.7 9 8.7C8.55817 8.7 8.2 9.05817 8.2 9.5C8.2 9.94183 8.55817 10.3 9 10.3Z"
            stroke="#656565"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
    </svg>
);