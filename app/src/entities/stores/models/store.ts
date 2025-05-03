import {TranslationStore} from "./TranslationStore.ts";
import {ProfileStore} from "./ProfileStore.ts";

export class RootStore {
    translationStore: TranslationStore;
    profileStore: ProfileStore;

    constructor() {
        this.translationStore = new TranslationStore(this);
        this.profileStore = new ProfileStore(this);
        // this.authStore = new AuthStore(this);
    }
}