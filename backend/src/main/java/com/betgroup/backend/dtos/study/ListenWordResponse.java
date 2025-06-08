package com.betgroup.backend.dtos.study;

import lombok.Data;

import java.util.List;

@Data
public class ListenWordResponse {
    private String screenType;
    private List<Exercise> exercises;

    public ListenWordResponse(List<Exercise> exercises) {
        this.screenType = "listen_word";
        this.exercises = exercises;
    }

    @Data
    public static class Exercise{
        private String audio;
        private String audioId;
        private int maxLength;
    }
}
