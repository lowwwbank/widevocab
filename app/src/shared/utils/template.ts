export const replacePlaceholders = (template: string, data: Record<string, unknown>) => (
    template
        ? (
            template.replace(/\{\{(\w+)\}\}/g, (_, k) => String(data[k] ?? _))
        )
        : ""
);

export const fillTemplate = (template: string | undefined, value: string | number): string =>
    (template ?? "").replace(/\{0\}/g, String(value));
