import {TranslationStore} from "./TranslationStore.ts";

export class RootStore {
    translationStore: TranslationStore;

    constructor() {
        this.translationStore = new TranslationStore(this);
        // this.authStore = new AuthStore(this);
    }
}