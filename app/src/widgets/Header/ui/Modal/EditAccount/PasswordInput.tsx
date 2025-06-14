import {type FC, useState} from "react";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";
import {validatePassword} from "../../../helpers/utils";
import {PasswordValidationError} from "../../../helpers/types";

interface IProps {
    value?: string;
    setValue: (value: string) => void;
    placeholder?: string;
}

export const PasswordInput: FC<IProps> = (
    {
        value = "",
        setValue
    }
) => {
    const {translation} = useTranslate();
    const [error, setError] = useState<PasswordValidationError | null>(null);

    const handlerChange = (value: string) => {
        setValue(value);
        setError(null);

        try {
            if (value.length > 0) {
                validatePassword(value);
            }
        } catch (error: unknown) {
            const e = error as Error;
            if (Object.values(PasswordValidationError).includes(e.message as PasswordValidationError)) {
                setError(e.message as PasswordValidationError);
            } else {
                console.error("Unexpected error:", error);
            }
        }
    };

    const getErrorMessage = (errorCode: PasswordValidationError | null): string => {
        if (!errorCode) return "";

        const errorMap = {
            [PasswordValidationError.TOO_SHORT]: translation["error.password.too_short"],
            [PasswordValidationError.MISSING_DIGIT]: translation["error.password.missing_digit"],
            [PasswordValidationError.MISSING_UPPERCASE]: translation["error.password.missing_uppercase"],
            [PasswordValidationError.MISSING_LOWERCASE]: translation["error.password.missing_lowercase"]
        };
        return errorMap[errorCode] || translation["common.error"];
    };

    return (
        <div className="space-y-2 w-full max-w-sm">
            <div
                className={cn(
                    "relative transition-all rounded-xl border px-4 py-3",
                    "flex items-center text-white border-[#656565] hover:border-white"
                )}
            >
                <input
                    type="password"
                    placeholder={translation["account.auth.field.password"]}
                    value={value}
                    onChange={(e) => handlerChange(e.target.value)}
                    className={cn(
                        "w-full bg-transparent outline-none placeholder-white/50 text-white"
                    )}
                />
            </div>
            {error && (
                <p className="text-[#FF6F61] text-sm">
                    {getErrorMessage(error)}
                </p>
            )}
        </div>
    );
};