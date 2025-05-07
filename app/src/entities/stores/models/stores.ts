import {TranslationStore} from "./TranslationStore";
import {ProfileStore} from "./ProfileStore";
import {StudyStatusStore} from "./StudyStatusStore";
import {StudyStore} from "./StudyStore";

export class RootStores {
    translationStore: TranslationStore;
    profileStore: ProfileStore;
    studyStatusStore: StudyStatusStore;
    studyStore: StudyStore;

    constructor() {
        this.translationStore = new TranslationStore(this);
        this.profileStore = new ProfileStore(this);
        this.studyStatusStore = new StudyStatusStore(this);
        this.studyStore = new StudyStore(this);
    }
}

export const stores = new RootStores();