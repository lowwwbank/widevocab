import type { FC, SVGAttributes } from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number
}

export const SettingsIcon: FC<IProps> = ({
    width,
    height,
    size,
    ...otherProps
}) => (
    <svg
        width={size || width || 19}
        height={size || height || 13}
        viewBox='0 0 19 13'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d='M1 3.07227H10.35M18 3.07227H15.45'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
        <path
            d='M18 9.92773H8.65M1 9.92773H3.55'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
        <path
            d='M12.8999 5.64286C14.3082 5.64286 15.4499 4.49159 15.4499 3.07143C15.4499 1.65127 14.3082 0.5 12.8999 0.5C11.4915 0.5 10.3499 1.65127 10.3499 3.07143C10.3499 4.49159 11.4915 5.64286 12.8999 5.64286Z'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
        <path
            d='M6.0999 12.5003C4.69158 12.5003 3.5499 11.349 3.5499 9.92885C3.5499 8.50869 4.69158 7.35742 6.0999 7.35742C7.50823 7.35742 8.6499 8.50869 8.6499 9.92885C8.6499 11.349 7.50823 12.5003 6.0999 12.5003Z'
            stroke='currentColor'
            strokeLinecap='round'
            strokeLinejoin='round'
        />
    </svg>
)
