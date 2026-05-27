export type AccuracyTier = "high" | "mid" | "low";

export interface IAccuracyInfo {
    percentage: number;
    tier: AccuracyTier;
    accent: string;
    accentBgStrong: string;
    accentBgSoft: string;
}

const PALETTE: Record<AccuracyTier, Omit<IAccuracyInfo, "percentage" | "tier">> = {
    high: {
        accent: "#43A047",
        accentBgStrong: "rgba(67, 160, 71, 0.16)",
        accentBgSoft: "rgba(67, 160, 71, 0.06)",
    },
    mid: {
        accent: "#F96443",
        accentBgStrong: "rgba(249, 100, 67, 0.16)",
        accentBgSoft: "rgba(249, 100, 67, 0.05)",
    },
    low: {
        accent: "#C62828",
        accentBgStrong: "rgba(198, 40, 40, 0.16)",
        accentBgSoft: "rgba(198, 40, 40, 0.05)",
    },
};

export const computeAccuracy = (cleanCorrect: number, mistakes: number): IAccuracyInfo => {
    const total = cleanCorrect + mistakes;
    const percentage = total === 0 ? 0 : Math.round((cleanCorrect / total) * 100);
    const tier: AccuracyTier =
        percentage >= 76 ? "high" : percentage >= 51 ? "mid" : "low";
    return {percentage, tier, ...PALETTE[tier]};
};
