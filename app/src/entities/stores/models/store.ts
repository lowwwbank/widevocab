import {TranslationStore} from "./TranslationStore";
import {ProfileStore} from "./ProfileStore";
import {StudyStatusStore} from "./StudyStatusStore";

export class RootStore {
    translationStore: TranslationStore;
    profileStore: ProfileStore;
    studyStatusStore: StudyStatusStore;

    constructor() {
        this.translationStore = new TranslationStore(this);
        this.profileStore = new ProfileStore(this);
        this.studyStatusStore = new StudyStatusStore(this);
        // this.authStore = new AuthStore(this);
    }
}

export const store = new RootStore();