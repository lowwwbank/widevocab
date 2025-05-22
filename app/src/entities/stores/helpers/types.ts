export interface IUserProfile {
    selectedLang: string;
    listLanguages: Record<string,  string>;
    name: string;
    email: string;
    userId: string;
    avatarUrl: string;
    lastDateTraining: string;
}

export interface IStudyStatus {
    dailyWordGoal: number;
    learnedWordsCount: number;
    inDictionary: number;
    totalLearned: number;
    avgPacePerDay: number;
}

export interface IWorldSearch {
    listWords: {
        word: string;
        translation: string;
        state: "learned" | "new" | "study";
    }[];
}

// Тип для слова с переводом и аудио
export interface IStudyWord {
    word: string;
    translation: string;
    audio?: string;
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
        word: string;
        audio: string;
        options: string[];
    }>;
}

// spelling_input
export interface IStudyScreenSpellingInput {
    screenType: "spelling_input";
    words: Array<{
        word: string; // перевод
        letters: Record<string, number>; // буквы и их количество
    }>;
}

// listen_word
export interface IStudyScreenListenWord {
    screenType: "listen_word";
    exercises: {
        audio: string;
        audioId: string;
        maxLength: number;
    }[];
}

// make_pairs
export interface IStudyScreenMakePairs {
    screenType: "make_pairs";
    pairs: {
        text: string[];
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