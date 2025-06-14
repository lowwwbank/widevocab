import type {FC} from "react";
import {CloseIcon} from "@/shared/icons";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    value: string;
    setValue: (value: string) => void;
    defaultValue: string;
}

export const NameInput: FC<IProps> = (
    {
        value,
        setValue,
        defaultValue = "",
    }
) => {
    const {translation} = useTranslate();

    const hasChanged = value !== defaultValue;
    const shouldShowIcon = value && hasChanged;

    return (
        <div className="space-y-2 w-full max-w-sm">
            <div
                className={cn(
                    "relative transition-all rounded-xl border px-4 py-3",
                    "flex items-center text-white border-[#656565] hover:border-white"
                )}
            >
                <input
                    type="text"
                    placeholder={translation["account.auth.field.name"]}
                    value={value}
                    onChange={(e) => setValue(e.target.value)}
                    className={cn(
                        "w-full bg-transparent outline-none placeholder-white/50 text-white"
                    )}
                />

                {shouldShowIcon && (
                    <button
                        type="button"
                        onClick={() => setValue(defaultValue)}
                        className="ml-2 text-white hover:text-red-500 transition-colors"
                    >
                        <CloseIcon size={11}/>
                    </button>
                )}
            </div>
        </div>
    );
};