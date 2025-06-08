package com.betgroup.backend.dtos.study;

import lombok.Data;

import java.util.List;

@Data
public class ChooseAnswerResponse {
    private String screenType;
    private List<Word> words;

    public ChooseAnswerResponse(List<Word> words) {
        this.screenType = "choose_answer";
        this.words = words;
    }

    @Data
    public static class Word{
        private String word;
        private String audio;
        private List<String> options;
    }
}