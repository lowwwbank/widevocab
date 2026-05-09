const rulesCache = new Map<string, Intl.PluralRules>();

const getRules = (lang: string): Intl.PluralRules => {
    let rules = rulesCache.get(lang);
    if (!rules) {
        rules = new Intl.PluralRules(lang);
        rulesCache.set(lang, rules);
    }
    return rules;
};

const pickForm = (count: number, lang: string, forms: [string, string, string]): string => {
    const category = getRules(lang).select(count);
    if (category === "one") return forms[0];
    if (category === "few") return forms[1];
    return forms[2];
};

/**
 * Базовый ключ должен иметь три формы: `<base>.one`, `<base>.few`, `<base>.many`.
 * Шаблон может содержать любой из двух плейсхолдеров — `{0}` или `{{count}}`, оба подставляются единообразно.
 * Для en CLDR `*.few` совпадает с `*.many` (Intl.PluralRules возвращает `other`).
 */
export const tPlural = (
    translation: Record<string, string>,
    lang: string | null,
    baseKey: string,
    count: number,
): string => {
    const template = pickForm(count, lang ?? "ru", [
        translation[`${baseKey}.one`] ?? "",
        translation[`${baseKey}.few`] ?? "",
        translation[`${baseKey}.many`] ?? "",
    ]);
    return template.replace(/\{0\}|\{\{count\}\}/g, String(count));
};
