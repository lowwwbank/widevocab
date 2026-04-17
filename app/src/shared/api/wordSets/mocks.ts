import type {
    IGetSetsParams,
    IWordSetDetails,
    IWordSetListResponse,
    IWordSetSummary,
} from "./types";

export const MOCK_SETS: IWordSetSummary[] = [
    {
        id: 1,
        name: "Basic 100",
        shortDescription:
            "100 самых частых английских слов — базовый словарный минимум для новичков.",
        difficulty: "BEGINNER",
        category: "general",
        wordCount: 100,
        imageUrl: null,
        isAdded: true,
    },
    {
        id: 2,
        name: "Travel Essentials",
        shortDescription:
            "Аэропорт, отель, транспорт и общение с местными — словарь для путешествий.",
        difficulty: "BEGINNER",
        category: "travel",
        wordCount: 50,
        imageUrl: null,
        isAdded: false,
    },
    {
        id: 3,
        name: "Food & Cooking",
        shortDescription: "Кухня и ресторан — блюда, ингредиенты, приготовление.",
        difficulty: "BEGINNER",
        category: "food",
        wordCount: 60,
        imageUrl: null,
        isAdded: false,
    },
    {
        id: 4,
        name: "Business English",
        shortDescription: "Переговоры, презентации и корпоративная переписка.",
        difficulty: "INTERMEDIATE",
        category: "business",
        wordCount: 80,
        imageUrl: null,
        isAdded: false,
    },
    {
        id: 5,
        name: "Academic Words",
        shortDescription: "Словарный запас для научных текстов и исследований.",
        difficulty: "ADVANCED",
        category: "academic",
        wordCount: 120,
        imageUrl: null,
        isAdded: false,
    },
    {
        id: 6,
        name: "Tech & IT",
        shortDescription: "Программирование, устройства и IT-сфера.",
        difficulty: "INTERMEDIATE",
        category: "technology",
        wordCount: 90,
        imageUrl: null,
        isAdded: false,
    },
    {
        id: 7,
        name: "Health & Body",
        shortDescription: "Здоровье, тело, медицина и здоровый образ жизни.",
        difficulty: "INTERMEDIATE",
        category: "health",
        wordCount: 70,
        imageUrl: null,
        isAdded: false,
    },
    {
        id: 8,
        name: "Sports & Fitness",
        shortDescription: "Виды спорта, тренировки и соревнования.",
        difficulty: "INTERMEDIATE",
        category: "sports",
        wordCount: 55,
        imageUrl: null,
        isAdded: false,
    },
];

export const MOCK_DETAILS: Record<number, IWordSetDetails> = {
    1: {
        id: 1,
        name: "Basic 100",
        shortDescription:
            "100 самых частых английских слов — базовый словарный минимум для новичков.",
        fullDescription:
            "100 наиболее часто используемых английских слов. Идеальный старт для новичков — базовый словарный запас для повседневного общения.",
        difficulty: "BEGINNER",
        category: "general",
        wordCount: 100,
        imageUrl: null,
        isAdded: true,
        words: [
            {studyLangWord: "life", userLangWord: "жизнь", isInDictionary: true},
            {studyLangWord: "time", userLangWord: "время", isInDictionary: true},
            {studyLangWord: "world", userLangWord: "мир", isInDictionary: true},
            {studyLangWord: "people", userLangWord: "люди", isInDictionary: true},
            {studyLangWord: "day", userLangWord: "день", isInDictionary: true},
        ],
    },
    2: {
        id: 2,
        name: "Travel Essentials",
        shortDescription:
            "Аэропорт, отель, транспорт и общение с местными — словарь для путешествий.",
        fullDescription:
            "Слова для путешествий: аэропорт, регистрация на рейс, отель, транспорт, заказ еды и бытовое общение с местными жителями.",
        difficulty: "BEGINNER",
        category: "travel",
        wordCount: 50,
        imageUrl: null,
        isAdded: false,
        words: [
            {studyLangWord: "airport", userLangWord: "аэропорт", isInDictionary: false},
            {studyLangWord: "hotel", userLangWord: "отель", isInDictionary: true},
            {studyLangWord: "ticket", userLangWord: "билет", isInDictionary: false},
            {studyLangWord: "luggage", userLangWord: "багаж", isInDictionary: false},
        ],
    },
    3: {
        id: 3,
        name: "Food & Cooking",
        shortDescription: "Кухня и ресторан — блюда, ингредиенты, приготовление.",
        fullDescription:
            "Лексика для кухни и ресторанов: блюда, ингредиенты, способы приготовления, меню и обсуждение вкусовых предпочтений.",
        difficulty: "BEGINNER",
        category: "food",
        wordCount: 60,
        imageUrl: null,
        isAdded: false,
        words: [
            {studyLangWord: "bread", userLangWord: "хлеб", isInDictionary: false},
            {studyLangWord: "water", userLangWord: "вода", isInDictionary: true},
            {studyLangWord: "meal", userLangWord: "еда", isInDictionary: false},
            {studyLangWord: "kitchen", userLangWord: "кухня", isInDictionary: false},
        ],
    },
    4: {
        id: 4,
        name: "Business English",
        shortDescription: "Переговоры, презентации и корпоративная переписка.",
        fullDescription:
            "Деловая лексика для переговоров, презентаций, корпоративной переписки и ежедневной коммуникации в офисе.",
        difficulty: "INTERMEDIATE",
        category: "business",
        wordCount: 80,
        imageUrl: null,
        isAdded: false,
        words: [
            {studyLangWord: "meeting", userLangWord: "встреча", isInDictionary: false},
            {studyLangWord: "email", userLangWord: "электронная почта", isInDictionary: false},
            {studyLangWord: "report", userLangWord: "отчёт", isInDictionary: false},
            {studyLangWord: "deadline", userLangWord: "срок", isInDictionary: true},
        ],
    },
    5: {
        id: 5,
        name: "Academic Words",
        shortDescription: "Словарный запас для научных текстов и исследований.",
        fullDescription:
            "Академический словарный запас для научных статей, исследований, эссе и обсуждений в университетской среде.",
        difficulty: "ADVANCED",
        category: "academic",
        wordCount: 120,
        imageUrl: null,
        isAdded: false,
        words: [
            {studyLangWord: "research", userLangWord: "исследование", isInDictionary: false},
            {studyLangWord: "essay", userLangWord: "эссе", isInDictionary: false},
            {studyLangWord: "thesis", userLangWord: "тезис", isInDictionary: false},
            {studyLangWord: "analysis", userLangWord: "анализ", isInDictionary: false},
        ],
    },
    6: {
        id: 6,
        name: "Tech & IT",
        shortDescription: "Программирование, устройства и IT-сфера.",
        fullDescription:
            "Технологическая лексика: программирование, устройства, архитектура систем и современная IT-терминология.",
        difficulty: "INTERMEDIATE",
        category: "technology",
        wordCount: 90,
        imageUrl: null,
        isAdded: false,
        words: [
            {studyLangWord: "code", userLangWord: "код", isInDictionary: true},
            {studyLangWord: "server", userLangWord: "сервер", isInDictionary: false},
            {studyLangWord: "database", userLangWord: "база данных", isInDictionary: false},
            {studyLangWord: "bug", userLangWord: "ошибка", isInDictionary: false},
        ],
    },
    7: {
        id: 7,
        name: "Health & Body",
        shortDescription: "Здоровье, тело, медицина и здоровый образ жизни.",
        fullDescription:
            "Слова о здоровье, теле, медицине, симптомах, визитах к врачу и здоровом образе жизни.",
        difficulty: "INTERMEDIATE",
        category: "health",
        wordCount: 70,
        imageUrl: null,
        isAdded: false,
        words: [
            {studyLangWord: "doctor", userLangWord: "доктор", isInDictionary: false},
            {studyLangWord: "hospital", userLangWord: "больница", isInDictionary: false},
            {studyLangWord: "pill", userLangWord: "таблетка", isInDictionary: false},
            {studyLangWord: "health", userLangWord: "здоровье", isInDictionary: true},
        ],
    },
    8: {
        id: 8,
        name: "Sports & Fitness",
        shortDescription: "Виды спорта, тренировки и соревнования.",
        fullDescription:
            "Спортивная лексика: виды спорта, тренировки, фитнес, оборудование и терминология соревнований.",
        difficulty: "INTERMEDIATE",
        category: "sports",
        wordCount: 55,
        imageUrl: null,
        isAdded: false,
        words: [
            {studyLangWord: "ball", userLangWord: "мяч", isInDictionary: false},
            {studyLangWord: "team", userLangWord: "команда", isInDictionary: false},
            {studyLangWord: "match", userLangWord: "матч", isInDictionary: false},
            {studyLangWord: "coach", userLangWord: "тренер", isInDictionary: false},
        ],
    },
};

export const buildMockPage = (params?: IGetSetsParams): IWordSetListResponse => {
    let filtered = [...MOCK_SETS];
    if (params?.difficulty && params.difficulty.length > 0) {
        const selected = params.difficulty;
        filtered = filtered.filter((s) => selected.includes(s.difficulty));
    }
    if (params?.category && params.category.length > 0) {
        const selected = params.category;
        filtered = filtered.filter((s) => selected.includes(s.category));
    }
    const page = params?.page ?? 0;
    const size = params?.size ?? 20;
    const totalElements = filtered.length;
    const totalPages = totalElements === 0 ? 0 : Math.ceil(totalElements / size);
    const start = page * size;
    const end = start + size;
    const sets = filtered.slice(start, end);
    const last = totalPages === 0 ? true : page >= totalPages - 1;
    return {
        sets,
        pagination: {
            page,
            size,
            totalElements,
            totalPages,
            last,
        },
    };
};
