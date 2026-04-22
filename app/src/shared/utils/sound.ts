// import {apiService} from "@/shared/api"; // восстановить при откате backend TTS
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

const pickBestVoice = (lang: string): SpeechSynthesisVoice | null => {
    if (!voicesLoaded) {
        cachedVoices = speechSynthesis.getVoices();
    }
    const matching = cachedVoices.filter(v => v.lang.startsWith(lang));
    if (matching.length === 0) return null;

    return matching.find(v => !v.localService)
        || matching.find(v => v.default)
        || matching[0];
};

export const handlePlaySound = (word: string, lang: string): SpeechSynthesisUtterance => {
    // отменяем любое активное/очередное произнесение, чтобы не накладывались два голоса
    window.speechSynthesis.cancel();

    const utterance = new SpeechSynthesisUtterance(word);
    utterance.lang = lang;
    utterance.rate = 0.9;

    const voice = pickBestVoice(lang);
    if (voice) utterance.voice = voice;

    // фолбэк на локальный голос при недоступности remote
    utterance.addEventListener("error", () => {
        if (voice && !voice.localService) {
            const localVoice = cachedVoices.find(
                v => v.lang.startsWith(lang) && v.localService
            );
            const retry = new SpeechSynthesisUtterance(word);
            retry.lang = lang;
            retry.rate = 0.9;
            if (localVoice) retry.voice = localVoice;
            window.speechSynthesis.cancel();
            window.speechSynthesis.speak(retry);
        }
    }, {once: true});

    window.speechSynthesis.speak(utterance);
    return utterance;
}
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
    // временно отключили backend TTS — все языки фолбэчат на browser SpeechSynthesis
    void audio;
    handlePlaySound(word, studyLanguage);
    // if (!audio?.audioData) {
    //     handlePlaySound(word, studyLanguage);
    //     return;
    // }
    // try {
    //     const audioBuffer = await decodeBase64Audio(audio.audioData, `audio/${audio.format}`);
    //     const audioContext = getAudioContext();
    //     const source = audioContext.createBufferSource();
    //     source.buffer = audioBuffer;
    //     source.connect(audioContext.destination);
    //     source.start();
    // } catch (e: unknown) {
    //     handlePlaySound(word, studyLanguage);
    // }
}

export const handlePlayAudioSound = async (wordId: number, word: string, studyLanguage = "en") => {
    // временно отключили backend TTS — все языки фолбэчат на browser SpeechSynthesis
    void wordId;
    handlePlaySound(word, studyLanguage);
    // try {
    //     const response = await apiService.dictionary.getWordAudio(wordId);
    //     if (!response?.audioData) {
    //         handlePlaySound(word, studyLanguage);
    //         return;
    //     }
    //     const audioBuffer = await decodeBase64Audio(response.audioData, `audio/${response.format}`);
    //     const audioContext = getAudioContext();
    //     const source = audioContext.createBufferSource();
    //     source.buffer = audioBuffer;
    //     source.connect(audioContext.destination);
    //     source.start();
    // } catch (e: unknown) {
    //     handlePlaySound(word, studyLanguage);
    // }
}