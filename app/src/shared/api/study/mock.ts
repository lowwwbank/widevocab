import type {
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
    audio: string;
}

const screens = [
    () => ({
        screenType: "add_word",
        words: (words as Word[]).slice(0, 5).map(w => ({
            word: w.word,
            translation: w.translation,
            audio: w.audio,
        })),
        requiredWordsCount: 5
    }) as IStudyScreenAddWord,
    () => ({
        screenType: "remember_word",
        words: (words as Word[]).slice(0, 5).map(w => ({
            word: w.word,
            translation: w.translation,
            audio: w.audio,
        }))
    }) as IStudyScreenRememberWord,
    () => ({
        screenType: "choose_answer",
        words: [
            {
                word: "Regret",
                audio: (words as Word[]).find(w => w.word === "Regret")?.audio,
                options: ["Заимствовать", "Подсказка", "Сожалеть", "Добраться", "Множество"]
            },
            {
                word: "Family",
                audio: (words as Word[]).find(w => w.word === "Family")?.audio,
                options: ["Брать взаймы", "Сожалеть", "Работать", "Семья", "Жить"]
            },
            {
                word: "Dream",
                audio: (words as Word[]).find(w => w.word === "Dream")?.audio,
                options: ["Мечтать", "Работать", "Жить", "Подсказка", "Множество"]
            },
            {
                word: "Work",
                audio: (words as Word[]).find(w => w.word === "Work")?.audio,
                options: ["Работать", "Жить", "Мечтать", "Сожалеть", "Брать взаймы"]
            },
            {
                word: "Life",
                audio: (words as Word[]).find(w => w.word === "Life")?.audio,
                options: ["Жизнь", "Жить", "Работать", "Мечтать", "Подсказка"]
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
exercises: [
            {
                audio: (words as Word[])[0]?.audio,
                audioId: "0",
                maxLength: 4
            },
            {
                audio: (words as Word[])[1]?.audio,
                audioId: "1",
                maxLength: 4
            },
            {
                audio: (words as Word[])[2]?.audio,
                audioId: "2",
                maxLength: 4
            },
            {
                audio: (words as Word[])[3]?.audio,
                audioId: "3",
                maxLength: 5
            },
            {
                audio: (words as Word[])[4]?.audio,
                audioId: "4",
                maxLength: 5
            }
        ]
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
    let idx = 2;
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
                audio: w.audio,
            }));
        },
         checkChooseAnswer(word: string, selectedOptions: string) {
            const found = (words as Word[]).find(w => w.word === word);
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
            const found = (words as Word[]).find(w => w.word === word);
            if (!found) {
                return ({status: false, position: -1, remainingLetters: {}});
            }

            const remainingLetters: Record<string, number> = {};
            for (const letter of found.word) {
                if (!currentInput.includes(letter)) {
                    remainingLetters[letter] = ((remainingLetters[letter] || 0) + 1);
                }
            }

            if (!remainingLetters[nextLetter]) {
                return ({status: false, position: -1, remainingLetters});
            }

            const position = [...found.word].findIndex((l, i) =>
                l === nextLetter && !currentInput.slice(0, i + 1).includes(nextLetter)
            );

            if (--remainingLetters[nextLetter] === 0) {
                delete remainingLetters[nextLetter];
            }

            return ({status: true, position, remainingLetters});
        },
        checkListenWord(audioId: string, word: string) {
            return ({
                status: words[Number(audioId)].word === word
            });
        },
        checkMakePairs(word: string, translation: string) {
            const found = (words as Word[]).find(w => w.word === word);
            return (
                found
                    ? (found.translation === translation)
                    : false
            );
        }
    };
}

export const studyMock = createStudyMock();