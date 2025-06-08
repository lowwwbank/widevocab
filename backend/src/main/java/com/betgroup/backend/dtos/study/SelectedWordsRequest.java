package com.betgroup.backend.dtos.study;

import lombok.Data;

import java.util.List;

@Data
public class SelectedWordsRequest {
    private List<Word> selectedWords;


    @Data
    public static class Word{
        private String word;
        private String translation;
    }
}
