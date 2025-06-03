import type {IWorldSearch} from "@/entities/stores/helpers/types";
import {words} from "@/shared/api/studyRepeat/mock/data";

const Words = function () {
    const listWords: IWorldSearch[] = words.map((item)=> ({
        word: item.word,
        translation: item.translation,
        state: "new"
    }));

    return ({
        get: listWords,
        search: (searchWords: string): IWorldSearch[] => listWords.filter(
            (item)=> item.word.startsWith(searchWords) || item.translation.startsWith(searchWords)
        )
    });
}
const createWordMock = () => {
    const words = Words();
    return {
        searchWords: (searchWords: string) => words.search(searchWords)
    }
}

export const wordsMock = createWordMock();