import type {FC, SVGAttributes} from 'react';

interface IProps extends SVGAttributes<SVGElement> {
    size?: number;
}

export const CloseIcon: FC<IProps> = (
    {width, height, size, ...otherProps}
) => (
    <svg
        xmlns="http://www.w3.org/2000/svg"
        width={size || width || 12}
        height={size || height || 12}
        viewBox="0 0 12 12"
        fill="none"
        className='shrink-0'
        {...otherProps}
    >
        <path
            d="M11.3719 0.857422L0.857422 11.3719M0.857422 0.857422L11.3719 11.3719"
              stroke="currentColor"
              strokeWidth="1.2"
              strokeLinecap="round"
              strokeLinejoin="round"
        />
    </svg>
);