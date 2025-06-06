package com.betgroup.backend.dtos.study;

import lombok.Data;

import java.util.List;

@Data
public class MakePairsResponse {
    private String screenType;
    private Pairs pairs;

    @Data
    public static class Pairs{
        private List<String> text;
        private List<String> translation;
    }
}
