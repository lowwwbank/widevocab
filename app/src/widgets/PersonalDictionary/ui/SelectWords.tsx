import type {FC} from "react";
import {cn} from "@heroui/react";
import {CheckIcon, DeleteIcon, SettingsIcon, CloseIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";
import {Sort} from "./Sort";

interface IProps {
    clickedChooseButton: boolean;
    setClickedChooseButton: (value: boolean) => void;
    handleCheckAll: () => void;
    isCheckAll: boolean;
    hasSelectedItems: boolean;
    handleDelete: () => void;
}

export const SelectWords: FC<IProps> = (
    {
        clickedChooseButton,
        setClickedChooseButton,
        handleCheckAll,
        isCheckAll,
        hasSelectedItems,
        handleDelete
    }
) => {
    const {translation} = useTranslate();

    return (
        <div className={cn(
            "flex items-center justify-between w-full",
            "flex-col sm:flex-row gap-[10px] sm:gap-0"
        )}>
            {clickedChooseButton ? (
                <div className={cn(
                    "flex items-center justify-between",
                    "bg-[#3E3D3D] p-[10px] rounded-[10px]",
                    "w-full sm:w-auto gap-4"
                )}>
                    <div className="flex items-center gap-3">
                        <label className="relative cursor-pointer">
                            <input
                                type="checkbox"
                                className="peer hidden"
                                checked={isCheckAll}
                                onChange={handleCheckAll}
                            />
                            <div className={cn(
                                "w-[16px] h-[16px] rounded-[5px]",
                                "border border-white flex items-center justify-center"
                            )}>
                                <CheckIcon
                                    size={12}
                                    className={cn(
                                        "text-white transition-opacity duration-200",
                                        isCheckAll ? "opacity-100" : "opacity-0"
                                    )}
                                />
                            </div>
                        </label>
                        <div className="text-white text-[14px] sm:text-[16px]">
                            {translation["widget.PersonalDictionary.selectAll"]}
                        </div>
                    </div>

                    <div className="flex items-center gap-[5px]">
                        {hasSelectedItems && (
                            <button
                                className="p-1 hover:opacity-80 transition-opacity cursor-pointer"
                                onClick={() => handleDelete()}
                            >
                                <DeleteIcon color="white" size={15}/>
                            </button>
                        )}
                        <button
                            className="p-1 hover:opacity-80 transition-opacity cursor-pointer"
                            onClick={() => setClickedChooseButton(false)}
                        >
                            <CloseIcon color="white" size={11}/>
                        </button>
                    </div>
                </div>
            ) : (
                <div
                    className={cn(
                        "flex items-center gap-[5px] cursor-pointer w-full sm:w-auto",
                    )}
                    onClick={() => setClickedChooseButton(true)}
                >
                    <SettingsIcon color="white" size={16}/>
                    <div className="text-white text-[14px] sm:text-[16px]">
                        {translation["widget.PersonalDictionary.selectWord"]}
                    </div>
                </div>
            )}
            <Sort/>
        </div>
    );
}