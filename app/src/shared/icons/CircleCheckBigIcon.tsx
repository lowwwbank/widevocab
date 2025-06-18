import type {FC, SVGAttributes} from "react";

interface IProps extends SVGAttributes<SVGElement> {
    size?: number;
}

export const CircleCheckBigIcon: FC<IProps> = (
    {width, height, size, ...otherProps}
) => (
    <svg
        xmlns="http://www.w3.org/2000/svg"
        width={size || width || 18}
        height={size || height || 19}
        viewBox="0 0 18 19"
        className="shrink-0"
        fill="none"
        {...otherProps}
    >
        <g clipPath="url(#clip0_257_342)">
            <path
                d="M16.8409 7.89881C17.2062 9.69185 16.9458 11.5559 16.1031 13.1802C15.2605 14.8045 13.8864 16.0908 12.2101 16.8247C10.5338 17.5585 8.65657 17.6954 6.89151 17.2127C5.12645 16.73 3.58023 15.6567 2.5107 14.1719C1.44117 12.6872 0.912977 10.8806 1.01421 9.05352C1.11544 7.22644 1.83998 5.48929 3.067 4.13175C4.29401 2.77422 5.94934 1.87836 7.75693 1.59358C9.56451 1.3088 11.4151 1.65231 13.0001 2.56682M6.60007 8.69881L9.00007 11.0988L17.0001 3.09882"
                stroke="#43A047" strokeLinecap="round" strokeLinejoin="round"
            />
        </g>
        <defs>
            <clipPath id="clip0_257_342">
                <rect width="18" height="18" fill="white" transform="translate(0 0.5)"/>
            </clipPath>
        </defs>
    </svg>
);