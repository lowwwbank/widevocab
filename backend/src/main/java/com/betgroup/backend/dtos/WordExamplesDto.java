package com.betgroup.backend.dtos;

import lombok.Data;

import java.util.List;

@Data
public class WordExamplesDto {
    private List<Example> examples;

    @Data
    public static class Example {
        private String id;
        private String text;
        private String translation;
    }

}
