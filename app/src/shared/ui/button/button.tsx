import {FC} from 'react';
import clsx from 'clsx';

type ButtonProps = {
    text: string;
    onClick?: () => void;
    variant?: 'colored' | 'outlined' | 'filled';
    className?: string;
};

export const Button: FC<ButtonProps> = (
    {
        text,
        onClick,
        variant = 'filled',
        className,
    }
) => {
    const baseClasses =
        'px-[14px] py-[10px] flex items-center justify-center rounded-[10px] text-[16px] transition-all duration-300 cursor-pointer w-[170px] h-[39px]';

    const variantClasses = {
        colored: 'bg-[#F96443] text-white hover:bg-[#ff7f50]',
        outlined: 'border border-white text-white hover:border-[#ff7f50] hover:text-[#ff7f50]',
        filled: 'bg-[#656565] text-white hover:bg-[#7C7C7C]',
    };

    return (
        <button
            onClick={onClick}
            className={clsx(baseClasses, variantClasses[variant], className)}
        >
            {text}
        </button>
    );
};
