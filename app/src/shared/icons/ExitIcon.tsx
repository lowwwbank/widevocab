import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const ExitIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 12}
        height={size || height || 13}
        viewBox='0 0 12 13'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M11.3719 1.35742L0.857422 11.8719M0.857422 1.35742L11.3719 11.8719'
            stroke='currentColor'
            strokeWidth='1.2'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
    </svg>
)
