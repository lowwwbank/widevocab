package com.betgroup.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class ChangeTranslationResponse {
    private boolean success;
    private Word word;

    @Data
    @AllArgsConstructor
    public static class Word{
        private String word;
        private String translation;
    }
}
