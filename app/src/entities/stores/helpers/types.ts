export interface IAlarmError {
    message: string;
    status?: string;
    errorType?: IErrorType;
}
export type IError = IAlarmError | null;
export type IErrorHandler = (error: IAlarmError) => void;
export type IErrorType = "profile" | "translation" | "study" | "study-repeat" | "study-status" | "dictionary"| string;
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
}

export interface IUserProfileEdit extends Omit<IUserProfile, 'nativeLanguage'> {
    selectLang: string;
}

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

export interface IWordAudio {
    id: number | null;
    audioData: string; // base64
    format: string;
    duration: number;
}

// Тип для слова с переводом и аудио
export interface IStudyWord {
    wordId: number;
    word: string;
    translation: string;
    audio?: IWordAudio | null;
}

// add_word
export interface IStudyScreenAddWord {
    screenType: "add_word";
    words: IStudyWord[];
    requiredWordsCount: number;
}


// remember_word
export interface IStudyScreenRememberWord {
    screenType: "remember_word";
    words: IStudyWord[];
}

// choose_answer
export interface IStudyScreenChooseAnswer {
    screenType: "choose_answer";
    words: Array<{
        wordId: number;
        word: string;
        audio: IWordAudio | null;
        options: string[];
    }>;
}

// spelling_input
export interface IStudyScreenSpellingInput {
    screenType: "spelling_input";
    words: Array<{
        wordId: number;
        studyLangWord: string;
        userLangWord: string;

        letters: Record<string, number>; // буквы и их количество
    }>;
}

// listen_word
export interface IStudyScreenListenWordExercise {
    wordId: number;
    audio: IWordAudio | null;
    word: string;
    maxLength: number;
}

export interface IStudyScreenListenWord {
    screenType: "listen_word";
    exercises: IStudyScreenListenWordExercise[];
}

// make_pairs
export interface IStudyScreenMakePairs {
    screenType: "make_pairs";
    pairs: {
        words: Array<{ wordId: number; text: string }>;
        translation: string[];
    }
}

// result
export interface IStudyScreenResult {
    screenType: "result";
    title: string;
    motivationalPhrase: string;
}

// main
export interface IStudyScreenMain {
    screenType: "main";
}

// result
export interface IStudyScreenResult {
    screenType: "result";
}

// Общий тип для экрана изучения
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
    examples: string[];
    langFrom: string;
    langTo: string;
    status: "learned" | "learning" | "new";
}

export type ISortDictionaryOption = "newest" | "oldest" | "az" | "za";

export interface IResponseListDictionary {
    dictionary: IWordItem[];
    total: number;
}