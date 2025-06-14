import type {FC} from "react";
import {cn} from "@heroui/react";
import {CheckIcon, CloseIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";
import {emailValidator} from "../../../helpers/utils";

interface IProps {
    value: string;
    setValue: (value: string) => void;
    defaultValue?: string;
}

export const EmailInput: FC<IProps> = (
    {
        value,
        setValue,
        defaultValue = ""
    }
) => {
    const {translation} = useTranslate();
    const hasChanged = (value !== defaultValue);
    const isValidEmail = emailValidator(value);

    const shouldShowError = hasChanged && value && !isValidEmail;
    const shouldShowIcon = value && (hasChanged || shouldShowError);

    return (
        <div className="space-y-2 w-full max-w-sm">
            <div
                className={cn(
                    "relative transition-border duration-200 rounded-xl border px-4 py-3",
                    "flex items-center text-white border-[#656565] hover:border-white"
                )}
            >
                <input
                    type="email"
                    placeholder={translation["account.auth.field.email"]}
                    value={value}
                    onChange={(e) => setValue(e.target.value)}
                    className={cn(
                        "w-full bg-transparent outline-none placeholder-white/50",
                        "text-white"
                    )}
                />

                {shouldShowIcon && (
                    <div
                        className="ml-2 text-white hover:text-[#FF6F61] transition-colors"
                    >
                        {shouldShowError ? (
                            <CloseIcon size={11} className="text-[#FF6F61]"/>
                        ) : isValidEmail ? (
                            <CheckIcon width={17} height={14} className="text-[#54D42C]"/>
                        ) : (
                            <CloseIcon size={11}/>
                        )}
                    </div>
                )}
            </div>

            {shouldShowError && (
                <p className="text-sm text-[#FF6F61]">{translation["error.email.invalid_format"]}</p>
            )}
        </div>
    );
};