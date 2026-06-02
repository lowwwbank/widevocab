import type {FC} from "react";
import type {IXpBreakdownItem, XpBreakdownType} from "@/entities/stores";
import {useTranslate} from "@/shared/hooks";

interface IProps {
    items: IXpBreakdownItem[];
}

const HIGHLIGHT_TYPES: ReadonlySet<XpBreakdownType> = new Set([
    "perfect_session",
    "good_session",
    "daily_goal",
    "word_mastered",
]);

const fillTemplate = (template: string, count: number, unit: number): string =>
    template.replace("{0}", String(count)).replace("{1}", String(unit));

const buildMath = (
    item: IXpBreakdownItem,
    translation: Record<string, string>,
): string => {
    if (item.type === "perfect_session" || item.type === "good_session") {
        return translation["widget.Result.xpBreakdown.bonusBadge"];
    }
    if (item.type === "daily_goal") {
        return translation["widget.Result.xpBreakdown.completedBadge"];
    }
    if (item.count !== undefined && item.unitAmount !== undefined) {
        return fillTemplate(
            translation["widget.Result.xpBreakdown.unitTemplate"],
            item.count,
            item.unitAmount,
        );
    }
    return "";
};

interface IRowProps {
    item: IXpBreakdownItem;
}

const BreakdownRow: FC<IRowProps> = ({item}) => {
    const {translation} = useTranslate();
    const isHighlighted = HIGHLIGHT_TYPES.has(item.type);
    const name = translation[`widget.Result.xpBreakdown.${item.type}`];
    const math = buildMath(item, translation);

    const rowBg = isHighlighted ? "bg-[rgba(67,160,71,0.14)]" : "bg-[rgba(255,255,255,0.035)]";
    const nameColor = isHighlighted ? "text-[#43A047]" : "text-[#E4E4E4]";
    const xpColor = isHighlighted ? "text-[#43A047]" : "text-[#FFFFFF]";

    return (
        <div className={`rounded-lg py-[9px] px-2.5 sm:py-[10px] sm:px-3 min-h-[42px] sm:min-h-[44px] ${rowBg}`}>
            <div className="flex items-center gap-3 sm:gap-4 min-h-[26px]">
                <span className={`flex-1 min-w-0 text-[13px] sm:text-[14px] leading-none ${nameColor}`}>
                    {name}
                </span>
                <span className="hidden sm:inline text-[13px] leading-none text-[#A5A5A5] whitespace-nowrap">
                    {math}
                </span>
                <strong className={`text-[16px] sm:text-[18px] leading-none font-bold whitespace-nowrap ${xpColor}`}>
                    +{item.amount}
                </strong>
            </div>
            <div className="sm:hidden mt-1 text-[12px] leading-none text-[#747474]">{math}</div>
        </div>
    );
};

export const ResultXpBreakdown: FC<IProps> = ({items}) => {
    const {translation} = useTranslate();
    if (items.length === 0) {
        return null;
    }
    return (
        <section
            className="rounded-[12px] border border-[rgba(255,255,255,0.12)] bg-[rgba(41,41,41,0.86)]
                shadow-[0_24px_60px_rgba(0,0,0,0.34)] p-[14px]"
        >
            <h3 className="m-0 mb-3 text-[15px] leading-none font-medium text-[#FFFFFF]">
                {translation["widget.Result.xpBreakdown.title"]}
            </h3>
            <div className="flex flex-col gap-2">
                {items.map((item) => (
                    <BreakdownRow key={item.type} item={item} />
                ))}
            </div>
        </section>
    );
};
