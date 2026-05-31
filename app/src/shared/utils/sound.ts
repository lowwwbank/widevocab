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
const BACKEND_TTS_LANGUAGES = ["en", "ru", "de"];

let sharedAudioContext: AudioContext | null = null;

const getAudioContext = (): AudioContext => {
    if (!sharedAudioContext) {
        sharedAudioContext = new (window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext)();
    }
    if (sharedAudioContext.state === "suspended") {
        sharedAudioContext.resume().catch(() => {});
    }
    return sharedAudioContext;
};

export async function decodeBase64Audio(base64String: string, mimeType = "audio/mp3") {
    const base64WithoutPrefix = base64String.replace(`data:${mimeType};base64,`, "");

    const audioContext = getAudioContext();
    const byteCharacters = atob(base64WithoutPrefix);
    const byteNumbers = new Array(byteCharacters.length);
    for (let i = 0; i < byteCharacters.length; i++) {
        byteNumbers[i] = byteCharacters.charCodeAt(i);
    }
    const byteArray = new Uint8Array(byteNumbers);

    try {
        return await audioContext.decodeAudioData(byteArray.buffer);
    } catch (e) {
        console.error("Ошибка декодирования аудио:", e);
        throw e;
    }
}

export const playInlineAudio = async (audio: IWordAudio | null | undefined, word: string, studyLanguage: string) => {
    if (!audio?.audioData) {
        handlePlaySound(word, studyLanguage);
        return;
    }
    const audioContext = getAudioContext();
    try {
        const audioBuffer = await decodeBase64Audio(audio.audioData, `audio/${audio.format}`);
        const source = audioContext.createBufferSource();
        source.buffer = audioBuffer;
        source.connect(audioContext.destination);
        source.start();
    } catch (e: unknown) {
        handlePlaySound(word, studyLanguage);
    }
};

export const handlePlayAudioSound = async (wordId: number, word: string, studyLanguage = "en") => {
    if (!BACKEND_TTS_LANGUAGES.includes(studyLanguage)) {
        handlePlaySound(word, studyLanguage);
        return;
    }
    const audioContext = getAudioContext();
    try {
        const response = await apiService.dictionary.getWordAudio(wordId);
        if (!response?.audioData) {
            handlePlaySound(word, studyLanguage);
            return;
        }
        const audioBuffer = await decodeBase64Audio(response.audioData, `audio/${response.format}`);
        const source = audioContext.createBufferSource();
        source.buffer = audioBuffer;
        source.connect(audioContext.destination);
        source.start();
    } catch (e: unknown) {
        handlePlaySound(word, studyLanguage);
    }
};