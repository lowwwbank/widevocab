type ErrorScreenLang = "ru" | "en";

interface ErrorScreenStrings {
    title: string;
    description: string;
    homeButton: string;
}

const DICTIONARY: Record<ErrorScreenLang, ErrorScreenStrings> = {
    ru: {
        title: "Страница не загрузилась",
        description: "Похоже, что-то пошло не так. Вернитесь на главную и попробуйте снова.",
        homeButton: "На главную",
    },
    en: {
        title: "The page didn't load",
        description: "Looks like something went wrong. Head back home and try again.",
        homeButton: "Go home",
    },
};

const resolveLang = (): ErrorScreenLang =>
    typeof navigator !== "undefined" && navigator.language.toLowerCase().startsWith("ru")
        ? "ru"
        : "en";

export const resolveErrorScreenText = (): ErrorScreenStrings => DICTIONARY[resolveLang()];
