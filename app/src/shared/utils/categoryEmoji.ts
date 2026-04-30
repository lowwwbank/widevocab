export const CATEGORY_EMOJI: Record<string, string> = {
    general: "📚",
    basic: "📚",
    travel: "✈️",
    food: "🍳",
    business: "💼",
    academic: "🎓",
    technology: "💻",
    health: "❤️",
    sports: "⚽",
};

export const getCategoryEmoji = (category: string): string =>
    CATEGORY_EMOJI[category?.toLowerCase()] ?? "📚";

const GENERAL_GRADIENT = "linear-gradient(135deg, #1f1f3d, #3b3b7a)";

export const CATEGORY_GRADIENT: Record<string, string> = {
    general: GENERAL_GRADIENT,
    basic: GENERAL_GRADIENT,
    travel: "linear-gradient(135deg, #1e3a5f, #2d6a9f)",
    food: "linear-gradient(135deg, #3d1f00, #8b4513)",
    business: "linear-gradient(135deg, #1a2340, #2c3e70)",
    academic: "linear-gradient(135deg, #1a3320, #2e6640)",
    technology: "linear-gradient(135deg, #2d1a3a, #5a3570)",
    health: "linear-gradient(135deg, #3a1a1a, #6e3535)",
    sports: "linear-gradient(135deg, #1a2a1a, #3a5a3a)",
};

export const getCategoryGradient = (category: string): string =>
    CATEGORY_GRADIENT[category?.toLowerCase()] ?? GENERAL_GRADIENT;
