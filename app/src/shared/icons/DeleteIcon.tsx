import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const DeleteIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 14}
        height={size || height || 15}
        viewBox='0 0 14 15'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M1 3.66667H13M11.6667 3.66667V13C11.6667 13.6667 11 14.3333 10.3333 14.3333H3.66667C3 14.3333 2.33333 13.6667 2.33333 13V3.66667M4.33333 3.66667V2.33333C4.33333 1.66667 5 1 5.66667 1H8.33333C9 1 9.66667 1.66667 9.66667 2.33333V3.66667M5.66667 7V11M8.33333 7V11'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
    </svg>
)
