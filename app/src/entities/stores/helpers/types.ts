export interface IAlarmError {
    message: string;
    status?: string;
    errorType?: IErrorType;
}
export type IError = IAlarmError | null;
export type IErrorHandler = (error: IAlarmError) => void;
export type IErrorType = "profile" | "translation" | "study" | "study-repeat" | "study-status" | "dictionary" | "catalog" | string;
export type IErrorSubscriptionKey = {
    status: number;
    errorType?: IErrorType;
};

export interface IUserProfile {
    nativeLanguage: string;
    studyLanguage: string;
    nativeLanguages: Record<string, string>;
    studyLanguages: Record<string, string>;
    name: string;
    email: string;
    userId: string;
    avatarUrl: string;
    lastDateTraining: string;
    role: "USER" | "ADMIN";
}

export type IUserProfileEdit = Omit<IUserProfile, 'nativeLanguage'>;

export interface IStudyStatus {
    dailyWordGoal: number;
    learnedWordsToday: number;
    totalInDictionary: number;
    totalLearned: number;
    averagePacePerDay: number;
    wordsToRepeat: number;
}

export type IWorldSearchState = "learned" | "new" | "study";
export interface IWorldSearch {
    wordId: number | null;
    word: string;
    translation: string;
    state: IWorldSearchState;
}

export interface IWordsSearchResult {
    listWords: IWorldSearch[];
    correctedQuery: string | null;
}

export interface IWordAudio {
    id: number | null;
    audioData: string; // base64
    format: string;
    duration: number;
}

export interface IStudyWord {
    wordId: number;
    word: string;
    translation: string;
    audio?: IWordAudio | null;
}

export interface IStudyScreenAddWord {
    screenType: "add_word";
    words: IStudyWord[];
    requiredWordsCount: number;
    hasMoreWords: boolean;
}

export interface IStudyAddWordListResponse {
    words: IStudyWord[];
    hasMoreWords: boolean;
}


export interface IStudyScreenRememberWord {
    screenType: "remember_word";
    words: IStudyWord[];
}

export interface IStudyScreenChooseAnswer {
    screenType: "choose_answer";
    words: Array<{
        wordId: number;
        word: string;
        audio: IWordAudio | null;
        options: string[];
    }>;
}

export interface IStudyScreenSpellingInput {
    screenType: "spelling_input";
    words: Array<{
        wordId: number;
        studyLangWord: string;
        userLangWord: string;

        letters: Record<string, number>;
    }>;
}

export interface IStudyScreenListenWordExercise {
    wordId: number;
    audio: IWordAudio | null;
    word: string;
    maxLength: number;
    letters?: Record<string, number>;
}

export interface IStudyScreenListenWord {
    screenType: "listen_word";
    exercises: IStudyScreenListenWordExercise[];
}

export interface IStudyScreenMakePairs {
    screenType: "make_pairs";
    pairs: {
        words: Array<{ wordId: number; text: string; audio: IWordAudio | null }>;
        translation: string[];
    }
}

export type ResultStateKey =
    | "STUDY_PERFECT"
    | "STUDY_WITH_MISTAKES"
    | "REPEAT_PERFECT"
    | "REPEAT_WITH_MISTAKES";

export type XpBreakdownType =
    | "new_words"
    | "reviewed_words"
    | "word_mastered"
    | "perfect_session"
    | "good_session"
    | "daily_goal";

export interface IXpBreakdownItem {
    type: XpBreakdownType;
    amount: number;
    count?: number;
    unitAmount?: number;
}

export interface IStudyScreenResult {
    screenType: "result";
    resultState: ResultStateKey;
    earnedXp: number;
    perfectBonus: boolean;
    wordsCount: number;
    perfectWordsCount: number;
    cleanWordsCount: number;
    acceptableWordsCount: number;
    dirtyWordsCount: number;
    xpBreakdown: IXpBreakdownItem[];
}

export interface IStudyScreenMain {
    screenType: "main";
}

export type IStudyScreen =
    | IStudyScreenAddWord
    | IStudyScreenRememberWord
    | IStudyScreenChooseAnswer
    | IStudyScreenSpellingInput
    | IStudyScreenListenWord
    | IStudyScreenMakePairs
    | IStudyScreenMain
    | IStudyScreenResult;

export interface IWordExample {
    id: string;
    text: string;
    translation: string;
}

export interface IWordItem {
    wordId: number;
    audioId: number;
    examples: IWordExample[];
    langFrom: string;
    langTo: string;
    status: "learned" | "learning" | "new";
}

export type ISortDictionaryOption = "newest" | "oldest" | "az" | "za";

export interface IResponseListDictionary {
    dictionary: IWordItem[];
    total: number;
}
