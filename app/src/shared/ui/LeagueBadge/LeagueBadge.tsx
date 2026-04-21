import type {CSSProperties, FC} from "react";
import {cn} from "@heroui/react";
import {getLeague} from "@/shared/utils/leagues";

type LeagueBadgeSize = "compact" | "medium" | "large" | "pageHero" | "hero";

interface IProps {
    leagueId: number;
    size: LeagueBadgeSize;
    className?: string;
}

const SIZE_CONTAINER: Record<LeagueBadgeSize, string> = {
    compact: "w-6 h-6",
    medium: "w-10 h-10",
    large: "w-[60px] h-[60px]",
    pageHero: "w-[88px] h-[88px] sm:w-24 sm:h-24",
    hero: "w-[100px] h-[100px] sm:w-[120px] sm:h-[120px]",
};

const SIZE_EMOJI: Record<LeagueBadgeSize, string> = {
    compact: "text-[14px]",
    medium: "text-[22px]",
    large: "text-[32px]",
    pageHero: "text-[44px] sm:text-[48px]",
    hero: "text-[52px] sm:text-[64px]",
};

const hexToRgba = (hex: string, alpha: number): string => {
    const h = hex.replace("#", "");
    const r = parseInt(h.slice(0, 2), 16);
    const g = parseInt(h.slice(2, 4), 16);
    const b = parseInt(h.slice(4, 6), 16);
    return `rgba(${r},${g},${b},${alpha})`;
};

export const LeagueBadge: FC<IProps> = ({leagueId, size, className}) => {
    const league = getLeague(leagueId);

    const buildShadow = (): string | undefined => {
        if (size === "large") {
            return "0 4px 12px rgba(0,0,0,0.25)";
        }
        if (size === "pageHero") {
            return `0 6px 18px ${hexToRgba(league.color, 0.22)}`;
        }
        if (size === "hero") {
            return `0 8px 24px ${hexToRgba(league.color, 0.18)}, 0 12px 32px rgba(0,0,0,0.35)`;
        }
        return undefined;
    };

    const style: CSSProperties = {
        background: league.gradient,
        boxShadow: buildShadow(),
    };

    return (
        <div
            className={cn(
                "rounded-full flex items-center justify-center flex-shrink-0",
                SIZE_CONTAINER[size],
                className,
            )}
            style={style}
            role="img"
            aria-label={league.name}
        >
            <span className={cn(SIZE_EMOJI[size], "select-none leading-none")} aria-hidden="true">
                {league.icon}
            </span>
        </div>
    );
};
