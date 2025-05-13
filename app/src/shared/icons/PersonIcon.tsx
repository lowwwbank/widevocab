import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const PersonIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 16}
        height={size || height || 21}
        viewBox='0 0 16 21'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M15 20V17.8889C15 16.7691 14.5786 15.6951 13.8284 14.9033C13.0783 14.1115 12.0609 13.6667 11 13.6667H5C3.93913 13.6667 2.92172 14.1115 2.17157 14.9033C1.42143 15.6951 1 16.7691 1 17.8889V20M12 5.22222C12 7.55409 10.2091 9.44444 8 9.44444C5.79086 9.44444 4 7.55409 4 5.22222C4 2.89035 5.79086 1 8 1C10.2091 1 12 2.89035 12 5.22222Z'
            stroke='currentColor'
            strokeWidth='1.5'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
    </svg>
)
