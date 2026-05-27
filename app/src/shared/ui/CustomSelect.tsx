import {type FC, type ReactNode, useEffect, useRef, useState} from "react";
import {cn} from "@heroui/react";

export interface CustomSelectOption {
    value: string;
    label: ReactNode;
}

interface IProps {
    value: string;
    options: CustomSelectOption[];
    onChange: (value: string) => void;
    label?: string;
    className?: string;
    disabled?: boolean;
}

export const CustomSelect: FC<IProps> = ({value, options, onChange, label, className, disabled = false}) => {
    const [isOpen, setIsOpen] = useState(false);
    const ref = useRef<HTMLDivElement>(null);

    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (isOpen && ref.current && !ref.current.contains(event.target as Node)) {
                setIsOpen(false);
            }
        };

        const handleEscape = (event: KeyboardEvent) => {
            if (event.key === "Escape") setIsOpen(false);
        };

        if (isOpen) {
            document.addEventListener("mousedown", handleClickOutside);
            document.addEventListener("keydown", handleEscape);
        }

        return () => {
            document.removeEventListener("mousedown", handleClickOutside);
            document.removeEventListener("keydown", handleEscape);
        };
    }, [isOpen]);

    const selectedOption = options.find((opt) => opt.value === value);

    const handleSelect = (optionValue: string) => {
        onChange(optionValue);
        setIsOpen(false);
    };

    return (
        <div className={cn("flex flex-col gap-2", className)}>
            {label && (
                <label className="text-[12px] text-[#A5A5A5]">{label}</label>
            )}
            <div className="relative" ref={ref}>
                <button
                    type="button"
                    onClick={() => !disabled && setIsOpen(!isOpen)}
                    disabled={disabled}
                    aria-expanded={isOpen}
                    aria-haspopup="listbox"
                    className={cn(
                        "w-full flex items-center justify-between gap-2",
                        "px-3 sm:px-4 py-2 sm:py-2.5",
                        "bg-[#292929] border border-[#656565] text-white",
                        "text-[14px] sm:text-[16px] select-none",
                        "transition-colors",
                        isOpen
                            ? "rounded-t-[10px] border-b-transparent"
                            : "rounded-[10px]",
                        disabled
                            ? "cursor-not-allowed opacity-60 bg-[#1D1A1A] border-[#515151]"
                            : "cursor-pointer"
                    )}
                >
                    <span className="truncate">{selectedOption?.label}</span>
                    <svg
                        width="20"
                        height="20"
                        viewBox="0 0 24 24"
                        fill="none"
                        xmlns="http://www.w3.org/2000/svg"
                        className={cn(
                            "shrink-0 w-4 h-4 sm:w-5 sm:h-5 transition-transform",
                            isOpen && "rotate-180"
                        )}
                    >
                        <path
                            d="M6 9L12 15L18 9"
                            stroke="#D1D1D1"
                            strokeWidth="1.5"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                        />
                    </svg>
                </button>

                {isOpen && (
                    <ul
                        role="listbox"
                        className="absolute top-full left-0 w-full bg-[#292929] border border-[#656565] border-t-0 rounded-b-[10px] z-30 overflow-hidden"
                    >
                        {options
                            .filter((opt) => opt.value !== value)
                            .map((opt, index, array) => (
                                <li
                                    key={opt.value}
                                    role="option"
                                    onClick={() => handleSelect(opt.value)}
                                    className={cn(
                                        "px-3 sm:px-4 py-2 sm:py-2.5",
                                        "text-white text-[14px] sm:text-[16px]",
                                        "cursor-pointer transition-colors hover:bg-[#3E3D3D]",
                                        index === array.length - 1 && "rounded-b-[10px]"
                                    )}
                                >
                                    {opt.label}
                                </li>
                            ))}
                    </ul>
                )}
            </div>
        </div>
    );
};
