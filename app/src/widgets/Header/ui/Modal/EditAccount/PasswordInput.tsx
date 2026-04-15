import {type FC, useState} from "react";
import {cn} from "@heroui/react";
import {useTranslate} from "@/shared/hooks";
import {EyeIcon, EyeOffIcon} from "@/shared/icons";

interface IProps {
    value?: string;
    setValue: (value: string) => void;
    onBlur?: () => void;
}

export const PasswordInput: FC<IProps> = (
    {
        value = "",
        setValue,
        onBlur,
    }
) => {
    const {translation} = useTranslate();
    const [show, setShow] = useState(false);

    return (
        <div className="space-y-2 w-full max-w-sm">
            <div
                className={cn(
                    "relative transition-all rounded-xl border px-4 py-3 pr-10",
                    "flex items-center text-white border-[#656565] hover:border-white"
                )}
            >
                <input
                    type={show ? "text" : "password"}
                    placeholder={translation["account.auth.field.password"]}
                    value={value}
                    onChange={(e) => setValue(e.target.value)}
                    onBlur={onBlur}
                    className={cn(
                        "w-full bg-transparent outline-none placeholder-white/50 text-white"
                    )}
                />
                <button
                    type="button"
                    tabIndex={-1}
                    onClick={() => setShow(v => !v)}
                    className="absolute right-3 top-1/2 -translate-y-1/2 text-[#A5A5A5] hover:text-white transition-colors outline-none focus:outline-none"
                >
                    {show ? <EyeOffIcon/> : <EyeIcon/>}
                </button>
            </div>
        </div>
    );
};
