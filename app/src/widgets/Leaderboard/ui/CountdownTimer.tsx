import {useEffect, useMemo, useState, type FC} from "react";
import {cn} from "@heroui/react";
import {observer} from "mobx-react-lite";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    secondsUntilReset: number;
    className?: string;
}

const formatCountdown = (secondsLeft: number, lang: string | null): string => {
    const isEn = lang === "en";
    const dUnit = isEn ? "d" : "д";
    const hUnit = isEn ? "h" : "ч";
    const mUnit = isEn ? "m" : "м";

    const safe = Math.max(0, Math.floor(secondsLeft));
    const totalMinutes = Math.floor(safe / 60);
    const days = Math.floor(totalMinutes / (24 * 60));
    const hours = Math.floor((totalMinutes % (24 * 60)) / 60);
    const minutes = totalMinutes % 60;

    if (days > 0) return `${days}${dUnit} ${hours}${hUnit}`;
    if (hours > 0) return `${hours}${hUnit} ${minutes}${mUnit}`;
    return `${minutes}${mUnit}`;
};

export const CountdownTimer: FC<IProps> = observer(({secondsUntilReset, className}) => {
    const {translation, currentLang} = useTranslate();
    const [secondsLeft, setSecondsLeft] = useState(secondsUntilReset);

    useEffect(() => {
        setSecondsLeft(secondsUntilReset);
    }, [secondsUntilReset]);

    useEffect(() => {
        const interval = setInterval(() => {
            setSecondsLeft((prev) => Math.max(0, prev - 60));
        }, 60_000);
        return () => clearInterval(interval);
    }, []);

    const formatted = useMemo(
        () => formatCountdown(secondsLeft, currentLang),
        [secondsLeft, currentLang],
    );

    return (
        <div
            className={cn(
                "flex w-full items-center justify-center gap-2",
                "sm:inline-flex sm:w-auto sm:justify-start",
                "bg-[#292929] border border-[#656565] rounded-[10px]",
                "px-[14px] py-[11px] sm:py-[10px]",
                "text-[13px] sm:text-[14px] text-[#E4E4E4]",
                "whitespace-nowrap",
                className,
            )}
        >
            <span aria-hidden className="text-[14px] leading-none">⏱</span>
            <span>{translation["leaderboard.countdown.label"]}</span>
            <span className="text-[#F96443] font-medium">{formatted}</span>
        </div>
    );
});
