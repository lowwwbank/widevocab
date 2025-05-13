import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const GlobeIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 14}
        height={size || height || 13}
        viewBox='0 0 14 13'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M7 12.5C10.3137 12.5 13 9.81371 13 6.5C13 3.18629 10.3137 0.5 7 0.5C3.68629 0.5 1 3.18629 1 6.5C1 9.81371 3.68629 12.5 7 12.5Z'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
            fill='transperent'
        />
        <path
            d='M1.6001 6.5H13.0001'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
            fill='currentColor'
        />
        <path
            d='M7 0.621094C8.48464 2.13614 9.4 4.21111 9.4 6.49989C9.4 8.78865 8.48464 10.8636 7 12.3786'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
            fill='transperent'
        />
        <path
            d='M7.0001 0.621094C5.51548 2.13614 4.6001 4.21111 4.6001 6.49989C4.6001 8.78865 5.51548 10.8636 7.0001 12.3786'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
            fill='transperent'
        />
    </svg>
)
