import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const LetterAIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 16}
        height={size || height || 18}
        viewBox='0 0 16 18'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M8.48087 1.59478L2.46058 18H0L6.93208 0H8.51834L8.48087 1.59478ZM13.5269 18L7.49414 1.59478L7.45667 0H9.04294L16 18H13.5269ZM13.2147 11.3365V13.2898H2.99766V11.3365H13.2147Z'
            fill='currentColor'
        />
    </svg>
)