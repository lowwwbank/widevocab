import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const RefreshIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 18}
        height={size || height || 17}
        viewBox="0 0 18 17"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        className="shrink-0"
        {...otherProps}
    >
        <path
            d="M17 8.5C17 6.37827 16.1571 4.34344 14.6569 2.84315C13.1566 1.34285 11.1217 0.5 9 0.5C6.76351 0.508413 4.61686 1.38109 3.00889 2.93556L1 4.94444M1 4.94444V0.5M1 4.94444H5.44444M1 8.5C1 10.6217 1.84285 12.6566 3.34315 14.1569C4.84344 15.6571 6.87827 16.5 9 16.5C11.2365 16.4916 13.3831 15.6189 14.9911 14.0644L17 12.0556M17 12.0556H12.5556M17 12.0556V16.5"
            stroke="currentColor"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
    </svg>
)