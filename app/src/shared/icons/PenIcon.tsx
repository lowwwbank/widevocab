import type {FC, SVGAttributes} from 'react'

interface IProps extends SVGAttributes<SVGElement> {
    size?: number;
}

export const PenIcon: FC<IProps> = (
    {
        width,
        height,
        size,
        ...otherProps
    }
) => (
    <svg
        width={size || width || 20}
        height={size || height || 20}
        viewBox='0 0 20 20'
        fill='none'
        xmlns='http://www.w3.org/2000/svg'
        className='shrink-0'
        {...otherProps}
    >
        <path
            d="M12.5434 4.4846L15.7659 7.70715M17.5174 5.94442C17.9433 5.51858 18.1826 4.94097 18.1827 4.33866C18.1828 3.73636 17.9436 3.15869 17.5178 2.73274C17.0919 2.3068 16.5143 2.06746 15.912 2.06738C15.3097 2.06731 14.7321 2.3065 14.3061 2.73234L3.55422 13.4868C3.36717 13.6733 3.22884 13.9029 3.15141 14.1555L2.08718 17.6616C2.06636 17.7313 2.06478 17.8053 2.08263 17.8758C2.10047 17.9463 2.13706 18.0106 2.18852 18.062C2.23998 18.1134 2.30439 18.1499 2.37491 18.1676C2.44544 18.1853 2.51944 18.1837 2.58908 18.1627L6.09598 17.0993C6.34828 17.0225 6.57788 16.8851 6.76465 16.6989L17.5174 5.94442Z"
            stroke="#D1D1D1"
            strokeWidth="0.772352"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
    </svg>
);