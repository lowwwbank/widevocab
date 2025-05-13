import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const CheckIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 17}
        height={size || height || 13}
        viewBox='0 0 17 13'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M1.37769 6.49902L6.23328 11.4974L15.8666 1.08496'
            stroke="currentColor"
            strokeWidth='1.5'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
    </svg>
)