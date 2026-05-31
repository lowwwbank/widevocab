import {apiService} from "@/shared/api";
import type {IWordAudio} from "@/entities/stores/helpers/types";

let voicesLoaded = false;
let cachedVoices: SpeechSynthesisVoice[] = [];

const loadVoices = (): Promise<SpeechSynthesisVoice[]> => {
    return new Promise((resolve) => {
        const voices = speechSynthesis.getVoices();
        if (voices.length > 0) {
            cachedVoices = voices;
            voicesLoaded = true;
            resolve(voices);
        } else {
            speechSynthesis.addEventListener("voiceschanged", () => {
                cachedVoices = speechSynthesis.getVoices();
                voicesLoaded = true;
                resolve(cachedVoices);
            }, {once: true});
        }
    });
};

if (typeof speechSynthesis !== "undefined") {
    loadVoices();
}
const NOVELTY_VOICE_NAMES = ["eddy", "flo", "grandma", "grandpa", "reed", "rocko", "sandy", "shelley"];

const isNoveltyVoice = (voice: SpeechSynthesisVoice): boolean => {
    const base = voice.name.split(" (")[0].trim().toLowerCase();
    return NOVELTY_VOICE_NAMES.includes(base);
};

const pickBestVoice = (lang: string): SpeechSynthesisVoice | null => {
    if (!voicesLoaded) {
        cachedVoices = speechSynthesis.getVoices();
    }
    const matching = cachedVoices.filter(v => v.lang.startsWith(lang));
    if (matching.length === 0) return null;
    const usable = matching.filter(v => !isNoveltyVoice(v));
    const pool = usable.length > 0 ? usable : matching;

    return pool.find(v => v.default) || pool[0];
};

export const handlePlaySound = (word: string, lang: string, rate = 0.9): SpeechSynthesisUtterance => {
    window.speechSynthesis.cancel();

    const utterance = new SpeechSynthesisUtterance(word);
    utterance.lang = lang;
    utterance.rate = rate;

    const voice = pickBestVoice(lang);
    if (voice) utterance.voice = voice;

    window.speechSynthesis.speak(utterance);
    return utterance;
}
export const playInlineAudio = (audio: IWordAudio | null | undefined, word: string, studyLanguage: string) => {
    if (!audio?.audioData) {
        handlePlaySound(word, studyLanguage);
        return;
    }
    const element = new Audio(`data:audio/${audio.format};base64,${audio.audioData}`);
    element.play().catch(() => handlePlaySound(word, studyLanguage));
};

export const prefetchWordAudio = async (wordId: number): Promise<IWordAudio | null> => {
    try {
        const response = await apiService.dictionary.getWordAudio(wordId);
        if (!response?.audioData) return null;
        return {
            id: response.id ? Number(response.id) : null,
            audioData: response.audioData,
            format: response.format,
            duration: response.duration,
        };
    } catch {
        return null;
    }
};
