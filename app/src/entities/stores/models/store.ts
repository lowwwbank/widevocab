import {TranslationStore} from "./TranslationStore.ts";
import {ProfileStore} from "./ProfileStore.ts";
import {StudyStatusStore} from "./StudyStatusStore.ts";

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