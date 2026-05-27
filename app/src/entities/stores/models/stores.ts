import {TranslationStore} from "./TranslationStore";
import {ProfileStore} from "./ProfileStore";
import {StudyStatusStore} from "./StudyStatusStore";
import {StudyStore} from "./StudyStore";
import {StudyRepeatStore} from "./StudyRepeatStore";
import {ErrorStore} from "./ErrorStore";
import {DictionaryStore} from "./DictionaryStore";
import {WordSetStore} from "./WordSetStore";
import {LeaderboardStore} from "./LeaderboardStore";
import {CatalogWordSetStore} from "./CatalogWordSetStore";

export class RootStores {
    translationStore: TranslationStore;
    profileStore: ProfileStore;
    studyStatusStore: StudyStatusStore;
    studyStore: StudyStore;
    studyRepeatStore: StudyRepeatStore;
    errorStore: ErrorStore;
    dictionaryStore: DictionaryStore;
    wordSetStore: WordSetStore;
    leaderboardStore: LeaderboardStore;
    catalogWordSetStore: CatalogWordSetStore;

    constructor() {
        this.translationStore = new TranslationStore(this);
        this.profileStore = new ProfileStore(this);
        this.studyStatusStore = new StudyStatusStore(this);
        this.studyStore = new StudyStore(this);
        this.studyRepeatStore = new StudyRepeatStore(this);
        this.errorStore = new ErrorStore(this);
        this.dictionaryStore = new DictionaryStore(this);
        this.wordSetStore = new WordSetStore(this);
        this.leaderboardStore = new LeaderboardStore(this);
        this.catalogWordSetStore = new CatalogWordSetStore(this);
    }
}

export const stores = new RootStores();