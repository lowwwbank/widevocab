export type InputMode = "TYPING" | "TYPING_DIACRITICS" | "LETTER_BANK";

const DIACRITICS_LANGS = new Set(["de", "es", "fr", "it"]);

export const getInputMode = (studyLanguage: string): InputMode => {
    if (studyLanguage === "ru") return "LETTER_BANK";
    if (DIACRITICS_LANGS.has(studyLanguage)) return "TYPING_DIACRITICS";
    return "TYPING";
};
