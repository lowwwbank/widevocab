import type {FC, SVGAttributes} from "react";

interface IProps extends SVGAttributes<SVGElement> {
    size?: number;
}

export const RefreshCcwIcon: FC<IProps> = (
    {width, height, size, ...otherProps}
) => (
    <svg
        xmlns="http://www.w3.org/2000/svg"
        width={size || width || 18}
        height={size || height || 19}
        viewBox="0 0 18 19"
        className='shrink-0'
        fill="none"
        {...otherProps}
    >
        <path
            d="M17 9.5C17 7.37827 16.1571 5.34344 14.6569 3.84315C13.1566 2.34285 11.1217 1.5 9 1.5C6.76351 1.50841 4.61686 2.38109 3.00889 3.93556L1 5.94444M1 5.94444V1.5M1 5.94444H5.44444M1 9.5C1 11.6217 1.84285 13.6566 3.34315 15.1569C4.84344 16.6571 6.87827 17.5 9 17.5C11.2365 17.4916 13.3831 16.6189 14.9911 15.0644L17 13.0556M17 13.0556H12.5556M17 13.0556V17.5"
            stroke="#43A047"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
    </svg>
);