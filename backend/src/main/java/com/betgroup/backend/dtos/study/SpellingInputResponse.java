package com.betgroup.backend.dtos.study;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SpellingInputResponse {
    private String screenType;
    private List<WordLetters> words;

    public SpellingInputResponse(List<WordLetters> words) {
        this.screenType = "spelling_input";
        this.words = words;
    }

    @Data
    public static class WordLetters {
        /** Слово на изучаемом языке (для идентификации при check) */
        private String studyLangWord;
        /** Слово на родном языке (для отображения) */
        private String userLangWord;
        /** Буквы слова на изучаемом языке и их количество */
        private Map<String, Integer> letters;
    }
}
