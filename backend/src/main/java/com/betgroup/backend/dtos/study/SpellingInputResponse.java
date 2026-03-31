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
        private String studyWord; // на изучаемом языке (для идентификации при check)
        private String word; // на родном языке (для отображения)
        private Map<String, Integer> letters; // буквы на изучаемом языке
    }
}
