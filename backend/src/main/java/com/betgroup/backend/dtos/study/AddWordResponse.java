package com.betgroup.backend.dtos.study;

import lombok.Data;

import java.util.List;

@Data
public class AddWordResponse {
    private String screenType;
    private List<WordDto> words;
    private int requiredWordsCount;
}
