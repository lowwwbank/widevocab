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