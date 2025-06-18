import type {FC, SVGAttributes} from "react";

interface IProps extends SVGAttributes<SVGElement> {
    size?: number;
}

export const CircleAddIcon: FC<IProps> = (
    {width, height, size, ...otherProps}
) => (
    <svg
        width={size || width || 19}
        height={size || height || 19}
        viewBox="0 0 19 19"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        className="shrink-0"
        {...otherProps}
    >
        <path
            d="M9.5 12.95V6.05M12.95 9.5H6.05M3.75 15.25C0.574362 12.0744 0.574362 6.92564 3.75 3.75C6.92564 0.574363 12.0744 0.574362 15.25 3.75C18.4256 6.92564 18.4256 12.0744 15.25 15.25C12.0744 18.4256 6.92564 18.4256 3.75 15.25Z"
            stroke="currentColor"
            strokeWidth="1.25"
            strokeLinecap="round"
            strokeLinejoin="round"
        />
    </svg>
);