package com.betgroup.backend.dtos.study;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SpellingInputResponse {
    private String screenType;
    private List<WordLetters> words;

    @Data
    public static class WordLetters {
        private String word;
        private Map<String, Integer> letters;
    }
}
