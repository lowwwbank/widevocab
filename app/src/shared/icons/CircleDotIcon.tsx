import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const CircleDotIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 18}
        height={size || height || 17}
        viewBox='0 0 19 13'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M9 16.5C13.4183 16.5 17 12.9183 17 8.5C17 4.08172 13.4183 0.5 9 0.5C4.58172 0.5 1 4.08172 1 8.5C1 12.9183 4.58172 16.5 9 16.5Z'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
        <path
            d='M9 9.3C9.44183 9.3 9.8 8.94183 9.8 8.5C9.8 8.05817 9.44183 7.7 9 7.7C8.55817 7.7 8.2 8.05817 8.2 8.5C8.2 8.94183 8.55817 9.3 9 9.3Z'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
    </svg>
)