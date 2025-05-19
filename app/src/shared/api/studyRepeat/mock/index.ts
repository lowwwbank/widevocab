import {
    IStudyScreen, IStudyScreenChooseAnswer,
    IStudyScreenListenWord,
    IStudyScreenMakePairs, IStudyScreenResult,
    IStudyScreenSpellingInput, IStudyWord
} from "@/entities/stores";
import {words} from "./data";


const screens = [
    () => ({
        screenType: "choose_answer",
        words: [
            {
                word: words[0].word,
                audio: words[0].audio,
                options: ["Заимствовать", "Подсказка", "Сожалеть", "Добраться", words[0].translation]
            },
            {
                word: words[1].word,
                audio: words[1].audio,
                options: [words[1].translation, "Сожалеть", "Работать", "Семья", "Животное"]
            },
            {
                word: words[2].word,
                audio: words[2].audio,
                options: ["Мечтать", words[2].translation, "Жить", "Подсказка", "Множество"]
            },
            {
                word: words[3].word,
                audio: words[3].audio,
                options: ["Работать", "Жить", words[3].translation, "Сожалеть", "Брать взаймы"]
            },
            {
                word: words[4].word,
                audio: words[4].audio,
                options: ["Жизнь", "Жить", words[4].translation, "Мечтать", "Подсказка"]
            },
            {
                word: words[5].word,
                audio: words[5].audio,
                options: ["Думать", "Сожалеть", "Работать", "Семья", words[5].translation]
            },
            {
                word: words[6].word,
                audio: words[6].audio,
                options: ["Любовь", words[6].translation, "Счастье", "Грусть", "Сила"]
            },
            {
                word: words[7].word,
                audio: words[7].audio,
                options: [words[7].translation, "Семья", "Работать", "Мечтать", "Жить"]
            },
            {
                word: words[8].word,
                audio: words[8].audio,
                options: ["Счастье", words[8].translation, "Сила", "Слабость", "Мужество"]
            },
            {
                word: words[9].word,
                audio: words[9].audio,
                options: ["Страх", "Успех", words[9].translation, "Мир", "Война"]
            },
            {
                word: words[10].word,
                audio: words[10].audio,
                options: ["Сожалеть", words[10].translation, "Работать", "Семья", "Жить"]
            },
            {
                word: words[11].word,
                audio: words[11].audio,
                options: ["Любовь", "Надежда", "Счастье", "Грусть", words[11].translation]
            },
            {
                word: words[12].word,
                audio: words[12].audio,
                options: ["Друг", words[12].translation, "Работать", "Мечтать", "Жить"]
            },
            {
                word: words[13].word,
                audio: words[13].audio,
                options: ["Счастье", "Грусть", "Сила", "Слабость", words[13].translation]
            },
            {
                word: words[14].word,
                audio: words[14].audio,
                options: [words[14].translation, "Успех", "Провал", "Мир", "Война"]
            },
            {
                word: words[15].word,
                audio: words[15].audio,
                options: ["Сожалеть", "Думать", "Работать", words[15].translation, "Жить"]
            },
            {
                word: words[16].word,
                audio: words[16].audio,
                options: ["Любовь", words[16].translation, "Счастье", "Грусть", "Сила"]
            },
            {
                word: words[17].word,
                audio: words[17].audio,
                options: [words[17].translation, "Семья", "Работать", "Мечтать", "Жить"]
            },
            {
                word: words[18].word,
                audio: words[18].audio,
                options: ["Счастье", words[18].translation, "Сила", "Слабость", "Мужество"]
            },
            {
                word: words[19].word,
                audio: words[19].audio,
                options: [words[19].translation, "Успех", "Провал", "Мир", "Война"]
            }
        ]
    }) as IStudyScreenChooseAnswer,
    () => ({
        screenType: "spelling_input",
        words: [
            {
                word: words[0].word,
                letters: {l: 1, i: 1, f: 1, e: 1}
            },
            {
                word: words[1].word,
                letters: {l: 1, i: 1, v: 1, e: 1}
            },
            {
                word: words[2].word,
                letters: {w: 1, o: 1, r: 1, k: 1}
            },
            {
                word: words[3].word,
                letters: {d: 1, r: 1, e: 1, a: 1, m: 1}
            },
            {
                word: words[4].word,
                letters: {t: 1, h: 1, i: 1, n: 1, k: 1}
            },
            {
                word: words[5].word,
                letters: {l: 1, o: 1, v: 1, e: 1}
            },
            {
                word: words[6].word,
                letters: {h: 1, o: 1, p: 1, e: 1}
            },
            {
                word: words[7].word,
                letters: {f: 1, r: 1, i: 1, e: 1, n: 1, d: 1}
            },
            {
                word: words[8].word,
                letters: {f: 1, a: 1, m: 1, i: 1, l: 1, y: 1}
            },
            {
                word: words[9].word,
                letters: {h: 1, a: 1, p: 2, i: 1, n: 1, e: 1, s: 1}
            },
            {
                word: words[10].word,
                letters: {s: 3, a: 1, d: 1, n: 1, e: 1}
            },
            {
                word: words[11].word,
                letters: {s: 1, t: 2, r: 1, e: 1, n: 1, g: 1, h: 1} 
            },
            {
                word: words[12].word,
                letters: {w: 1, e: 2, a: 1, k: 1, n: 1, s: 2} 
            },
            {
                word: words[13].word,
                letters: {c: 1, o: 1, u: 1, r: 1, a: 1, g: 1, e: 1}
            },
            {
                word: words[14].word,
                letters: {f: 1, e: 1, a: 1, r: 1}
            },
            {
                word: words[15].word,
                letters: {s: 1, u: 1, c: 3, e: 1} 
            },
            {
                word: words[16].word,
                letters: {f: 1, a: 1, i: 1, l: 1, u: 1, r: 1, e: 1} 
            },
            {
                word: words[17].word,
                letters: {p: 1, e: 2, a: 1, c: 1} 
            },
            {
                word: words[18].word,
                letters: {w: 1, a: 1, r: 1}
            },
            {
                word: words[19].word,
                letters: {r: 2, e: 2, g: 1, t: 1}
            }
        ]
    }) as IStudyScreenSpellingInput,
    () => ({
        screenType: "listen_word",
        exercises: [
            {
                audio: words[0]?.audio,
                audioId: "0",
                maxLength: 4
            },
            {
                audio: words[1]?.audio,
                audioId: "1",
                maxLength: 4
            },
            {
                audio: words[2]?.audio,
                audioId: "2",
                maxLength: 4
            },
            {
                audio: words[3]?.audio,
                audioId: "3",
                maxLength: 5
            },
            {
                audio: words[4]?.audio,
                audioId: "4",
                maxLength: 5
            },
            {
                audio: words[5]?.audio,
                audioId: "5",
                maxLength: 5
            },
            {
                audio: words[6]?.audio,
                audioId: "6",
                maxLength: 5
            },
            {
                audio: words[7]?.audio,
                audioId: "7",
                maxLength: 5
            },
            {
                audio: words[8]?.audio,
                audioId: "8",
                maxLength: 5
            },
            {
                audio: words[9]?.audio,
                audioId: "9",
                maxLength: 5
            },
            {
                audio: words[10]?.audio,
                audioId: "10",
                maxLength: 5
            },
            {
                audio: words[11]?.audio,
                audioId: "11",
                maxLength: 5
            },
            {
                audio: words[12]?.audio,
                audioId: "12",
                maxLength: 5
            },
            {
                audio: words[13]?.audio,
                audioId: "13",
                maxLength: 5
            },
            {
                audio: words[14]?.audio,
                audioId: "14",
                maxLength: 5
            },
            {
                audio: words[15]?.audio,
                audioId: "15",
                maxLength: 5
            },
            {
                audio: words[16]?.audio,
                audioId: "16",
                maxLength: 5
            },
            {
                audio: words[17]?.audio,
                audioId: "17",
                maxLength: 5
            },
            {
                audio: words[18]?.audio,
                audioId: "18",
                maxLength: 5
            },
            {
                audio: words[19]?.audio,
                audioId: "19",
                maxLength: 5
            }
        ]
    }) as IStudyScreenListenWord,
    () => ({
        screenType: "make_pairs",
        pairs: {
            text: ["Life", "Live", "Work", "Dream"],
            translation: ["Жизнь", "Жить", "Работать", "Мечтать"]
        }
    }) as IStudyScreenMakePairs,
    ()=>({
        screenType: "result",
        title: "Тренировка закончена",
        motivationalPhrase: "Молодец, ты на верном пути!"
    }) as IStudyScreenResult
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
            return words.slice(5, 10).map(w => ({
                word: w.word,
                translation: w.translation,
                audio: w.audio
            }));
        },
        checkChooseAnswer(word: string, selectedOptions: string) {
            const found = words.find(w => w.word === word);
            return (
                found
                    ? ({
                        success: (found.translation === selectedOptions),
                        correctAnswer: found.translation
                    })
                    : ({
                        success: false,
                        correctAnswer: ""
                    })
            );
        },
        checkSpellingInput(word: string, currentInput: string, nextLetter: string) {
            const found = words.find(w => w.translation.toLowerCase() === word.toLowerCase());
            if (!found) {
                return ({
                    status: false
                });
            }

            const targetWord = found.word.toLowerCase();
            const currentInputLower = currentInput.toLowerCase();
            const nextLower = nextLetter.toLowerCase();

            const expectedPrefix = targetWord.slice(0, currentInputLower.length);
            if (expectedPrefix !== currentInputLower) {
                return ({status: false});
            }

            const expectedNextChar = targetWord[currentInputLower.length] || "";
            return ({
                status: expectedNextChar === nextLower
            });
        },
        checkListenWord(audioId: string, word: string) {
            return ({
                status: words[Number(audioId)].word.toLowerCase() === word.toLowerCase()
            });
        },
        checkMakePairs(word: string, translation: string) {
            const found = words.find(w => w.word === word);
            return ({
                status: found
                    ? (found.translation === translation)
                    : false
            });
        }
    };
}

export const studyMock = createStudyMock();