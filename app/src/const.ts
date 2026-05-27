export const NAVIGATION = {
    LK: "/",
    ERROR: "/error",
    AUTH: "/auth",
    LOGIN: "/auth/login",
    REGISTER: "/auth/register",
    STUDY: "/study",
    REPEAT_WORDS: "/repeat-words",
    WORD_SETS: "/word-sets",
    LEADERBOARD: "/leaderboard",
    ADMIN_WORD_SETS: "/admin/word-sets",
    ADMIN_WORD_SET_NEW: "/admin/word-sets/new",
    ADMIN_WORD_SET_EDIT: (id: number | string) => `/admin/word-sets/${id}/edit`,
    PRIVACY_POLICY: "/privacy-policy",
    TERMS: "/terms",
}

export const LEGAL_DOCUMENT_VERSION = "1.0.0";
