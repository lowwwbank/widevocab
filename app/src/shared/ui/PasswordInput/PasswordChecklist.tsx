import type {FC} from "react";
import type {PasswordChecks} from "@/shared/hooks";

interface IProps {
    checks: PasswordChecks;
    translations: Record<string, string>;
}

const RULES: Array<{ key: keyof PasswordChecks; tKey: string }> = [
    {key: "minLength", tKey: "account.auth.password.minLength"},
    {key: "hasDigit", tKey: "account.auth.password.hasDigit"},
    {key: "hasUppercase", tKey: "account.auth.password.hasUppercase"},
    {key: "hasLowercase", tKey: "account.auth.password.hasLowercase"},
];

export const PasswordChecklist: FC<IProps> = ({checks, translations}) => (
    <ul className="flex flex-col gap-1 text-[12px] mt-[-4px]">
        {RULES.map(rule => {
            const ok = checks[rule.key];
            return (
                <li
                    key={rule.key}
                    className="flex items-center gap-2"
                    style={{color: ok ? "#43A047" : "#A5A5A5"}}
                >
                    <span style={{color: ok ? "#43A047" : "#606060"}}>
                        {ok ? "✓" : "○"}
                    </span>
                    <span>{translations[rule.tKey]}</span>
                </li>
            );
        })}
    </ul>
);
