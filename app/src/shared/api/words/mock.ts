import {IWorldSearch} from "@/entities/stores/helpers/types.ts";

export const searchWords = (searchWords: string): IWorldSearch => ({
    "listWords": [
        {
            "word": `${searchWords}`,
            "translation": "Жизнь",
            "state": "learned" //выучено слово
        },
        {
            "word": `${searchWords}belt`,
            "translation": "Спасательный круг",
            "state": "new" //нет в словаре, будет отображаться "+"
        },
        {
            "word": `${searchWords}blood`,
            "translation": "Жизненная основа",
            "state": "study" //добавили в словарь, но не приступили к изучению
        }
    ]
})