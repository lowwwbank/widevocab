import {
    IStudyScreen, IStudyScreenAddWord, IStudyScreenChooseAnswer,
    IStudyScreenListenWord,
    IStudyScreenMakePairs, IStudyScreenRememberWord,
    IStudyScreenSpellingInput, IStudyWord
} from "@/entities/stores";

const words = [
    {word: "Life", translation: "Жизнь"},
    {word: "Live", translation: "Жить"},
    {word: "Work", translation: "Работать"},
    {word: "Dream", translation: "Мечтать"},
    {word: "Think", translation: "Думать"},
    {word: "Love", translation: "Любовь"},
    {word: "Hope", translation: "Надежда"},
    {word: "Friend", translation: "Друг"},
    {word: "Family", translation: "Семья"},
    {word: "Happiness", translation: "Счастье"},
    {word: "Sadness", translation: "Грусть"},
    {word: "Strength", translation: "Сила"},
    {word: "Weakness", translation: "Слабость"},
    {word: "Courage", translation: "Мужество"},
    {word: "Fear", translation: "Страх"},
    {word: "Success", translation: "Успех"},
    {word: "Failure", translation: "Провал"},
    {word: "Peace", translation: "Мир"},
    {word: "War", translation: "Война"},
    {word: "Regret", translation: "Сожалеть"}
];

interface Word {
    word: string;
    translation: string;
    audioWord?: string;
    audioTranslation?: string;
}

/**
 * Генерирует аудио для каждого слова и перевода, добавляя поля audioWord и audioTranslation.
 * Работает только в браузере!
 */
export async function generateAudioForWords(wordsArr: Word[]): Promise<Word[]> {
    for (const w of wordsArr) {
        w.audioWord = await textToSpeechBase64(w.word, 'en-US');
        w.audioTranslation = await textToSpeechBase64(w.translation, 'ru-RU');
    }
    return wordsArr;
}

/**
 * Генерирует base64 аудио для текста с помощью Web Speech API (только браузер)
 */
export async function textToSpeechBase64(text: string, lang: string = 'en-US'): Promise<string> {
    return new Promise((resolve, reject) => {
        const synth = window.speechSynthesis;
        const utter = new window.SpeechSynthesisUtterance(text);
        utter.lang = lang;

        const AudioCtx = window.AudioContext || (window as any).webkitAudioContext;
        const audioContext = new AudioCtx();
        const dest = audioContext.createMediaStreamDestination();
        const mediaRecorder = new window.MediaRecorder(dest.stream);

        const chunks: BlobPart[] = [];
        mediaRecorder.ondataavailable = e => chunks.push(e.data);
        mediaRecorder.onstop = async () => {
            const blob = new Blob(chunks, {type: 'audio/webm'});
            const reader = new FileReader();
            reader.onloadend = () => {
                if (typeof reader.result === 'string') {
                    const base64 = reader.result.split(',')[1];
                    resolve(`data:audio/webm;base64,${base64}`);
                } else {
                    reject(new Error('Ошибка чтения аудио'));
                }
            };
            reader.onerror = reject;
            reader.readAsDataURL(blob);
        };

        mediaRecorder.start();
        utter.onend = () => {
            mediaRecorder.stop();
            audioContext.close();
        };

        synth.speak(utter);
    });
}

export {words};

const screens = [
    () => ({
        screenType: "add_word",
        words: (words as Word[]).slice(0, 5).map(w => ({
            word: w.word,
            translation: w.translation,
            audio: w.audioWord,
        })),
        requiredWordsCount: 5
    }) as IStudyScreenAddWord,
    () => ({
        screenType: "remember_word",
        words: (words as Word[]).slice(0, 5).map(w => ({
            word: w.word,
            translation: w.translation,
            audio: w.audioWord,
            audioTranslation: w.audioTranslation
        }))
    }) as IStudyScreenRememberWord,
    () => ({
        screenType: "choose_answer",
        words: [
            {
                word: "Regret",
                audio: (words as Word[]).find(w => w.word === "Regret")?.audioWord,
                options: ["Заимствовать", "Подсказка", "Сожалеть", "Добраться", "Множество"]
            }
        ]
    }) as IStudyScreenChooseAnswer,
    () => ({
        screenType: "spelling_input",
        words: [
            {
                word: "Жизнь",
                letters: {l: 1, i: 1, f: 1, e: 1}
            }
        ]
    }) as IStudyScreenSpellingInput,
    () => ({
        screenType: "listen_word",
        audio: (words as Word[])[0]?.audioWord,
        audioId: "1",
        maxLength: 10
    }) as IStudyScreenListenWord,
    () => ({
        screenType: "make_pairs",
        text: ["Life", "Live", "Work", "Dream"],
        translation: ["Жизнь", "Жить", "Работать", "Мечтать"]
    }) as IStudyScreenMakePairs,
    () => ({
        screenType: "main"
    }) as IStudyScreen
];

export function createStudyMock() {
    let idx = 0;
    return {
        next(): IStudyScreen {
            const res = screens[idx]();
            idx = (idx + 1) % screens.length;
            return res;
        },
        getAddWordNextList(): IStudyWord[] {
            return (words as Word[]).slice(5, 10).map(w => ({
                word: w.word,
                translation: w.translation,
                audio: w.audioWord,
            }));
        }
    };
}

export const studyMock = createStudyMock();