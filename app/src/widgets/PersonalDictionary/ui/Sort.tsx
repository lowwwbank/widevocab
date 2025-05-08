import {useState, useEffect, useRef} from "react";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";

type SortOption = "newest" | "oldest" | "az" | "za";

export const Sort = () => {
    const [isOpen, setIsOpen] = useState(false);
    const [selectedSort, setSelectedSort] = useState<SortOption>("newest");
    const ref = useRef<HTMLDivElement>(null);
    const {translation} = useTranslate();
    const sortOptions: Record<SortOption, string> = {
        newest: translation['widget.PersonalDictionary.sort.newFirst'],
        oldest: translation['widget.PersonalDictionary.sort.newLast'],
        az: translation['widget.PersonalDictionary.sort.fromAZ'],
        za: translation['widget.PersonalDictionary.sort.fromZA']
    };
    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (isOpen && ref.current && !ref.current.contains(event.target as Node)) {
                setIsOpen(false);
            }
        };

        if (isOpen) {
            document.addEventListener("mousedown", handleClickOutside);
        }

        return () => {
            document.removeEventListener("mousedown", handleClickOutside);
        };
    }, [isOpen]);

    const handleSelect = (option: SortOption) => {
        setSelectedSort(option);
        setIsOpen(false);
    };

    return (
        <div className="relative" ref={ref}>
            <div
                className={cn(
                    "select-none flex items-center gap-[7px] cursor-pointer  rounded-[8px] px-4 py-[10px]",
                    isOpen && "rounded-b-none bg-[#1E1E1E]"
                )}
                onClick={() => setIsOpen(!isOpen)}
            >
                <span className="text-white text-[16px] font-normal">{sortOptions[selectedSort]}</span>
                <svg
                    width="24"
                    height="24"
                    viewBox="0 0 24 24"
                    fill="none"
                    xmlns="http://www.w3.org/2000/svg"
                    className={cn("transition-transform", isOpen && "rotate-180")}
                >
                    <path d="M6 9L12 15L18 9" stroke="white" strokeWidth="1" strokeLinecap="round"
                          strokeLinejoin="round"/>
                </svg>
            </div>

            {isOpen && (
                <div className="absolute top-full left-0 w-full bg-[#1E1E1E] rounded-b-[8px] z-50">
                    {Object.entries(sortOptions)
                        .filter(([value]) => value !== selectedSort)
                        .map(([value, label], index, array) => (
                            <div
                                key={value}
                                className={cn(
                                    "text-white text-[16px] px-4 py-[10px] cursor-pointer transition-colors",
                                    index === 0 && "pt-[6px]",
                                    index === array.length - 1 && "pb-[6px] rounded-b-[8px]"
                                )}
                                onClick={() => handleSelect(value as SortOption)}
                            >
                                {label}
                            </div>
                        ))}
                </div>
            )}
        </div>
    );
}