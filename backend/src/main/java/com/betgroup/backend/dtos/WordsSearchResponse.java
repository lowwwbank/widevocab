package com.betgroup.backend.dtos;

import lombok.Data;
import java.util.List;

@Data
public class WordsSearchResponse {
    private List<WordSuggestion> listWords;

    @Data
    public static class WordSuggestion {
        private String word;
        private String translation;
        private WordState state;
    }
}
