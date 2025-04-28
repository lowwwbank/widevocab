const replacePlaceholders = (template: string, data: Record<string, unknown>) => (
    template.replace(/\{\{(\w+)\}\}/g, (_, k) => String(data[k] ?? _))
);