interface IUserProfile {
    selectedLang: string;
    listLanguages: Record<string,  string>;
    name: string;
    email: string;
    userId: string;
    avatarUrl: string;
    lastDateTraining: string;
}