import {apiService} from "@/shared/api";
import type {IWordAudio} from "@/entities/stores/helpers/types";

export const handlePlaySound = (word: string, lang: string) => {
    const utterance = new SpeechSynthesisUtterance(word);
    utterance.lang = lang;
    window.speechSynthesis.speak(utterance);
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
    if (!audio?.audioData) {
        handlePlaySound(word, studyLanguage);
        return;
    }
    try {
        const audioBuffer = await decodeBase64Audio(audio.audioData, `audio/${audio.format}`);
        const audioContext = getAudioContext();
        const source = audioContext.createBufferSource();
        source.buffer = audioBuffer;
        source.connect(audioContext.destination);
        source.start();
    } catch (e: unknown) {
        handlePlaySound(word, studyLanguage);
    }
}

export const handlePlayAudioSound = async (word: string, studyLanguage = "en") => {
    try {
        const response = await apiService.dictionary.getWordAudio(word);
        if (!response?.audioData) {
            handlePlaySound(word, studyLanguage);
            return;
        }
        const audioBuffer = await decodeBase64Audio(response.audioData, `audio/${response.format}`);
        const audioContext = getAudioContext();
        const source = audioContext.createBufferSource();
        source.buffer = audioBuffer;
        source.connect(audioContext.destination);
        source.start();
    } catch (e: unknown) {
        handlePlaySound(word, studyLanguage);
    }
}