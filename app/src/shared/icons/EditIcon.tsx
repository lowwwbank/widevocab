import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const EditIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 15}
        height={size || height || 15}
        viewBox='0 0 15 15'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M9.44152 3.08386L12.1363 5.77865M13.6009 4.3046C13.9571 3.9485 14.1572 3.46548 14.1573 2.96182C14.1573 2.45815 13.9573 1.97509 13.6012 1.6189C13.2451 1.2627 12.7621 1.06256 12.2585 1.0625C11.7548 1.06244 11.2717 1.26246 10.9156 1.61856L1.92449 10.6118C1.76807 10.7677 1.65239 10.9598 1.58764 11.1709L0.697697 14.1029C0.680286 14.1611 0.678971 14.223 0.693891 14.282C0.708812 14.3409 0.739412 14.3948 0.782445 14.4377C0.825478 14.4807 0.879338 14.5112 0.938311 14.526C0.997285 14.5408 1.05917 14.5394 1.11741 14.5219L4.04998 13.6326C4.26096 13.5685 4.45296 13.4535 4.60914 13.2978L13.6009 4.3046Z'
            stroke='currentColor'
            strokeWidth='0.772352'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
    </svg>
)
