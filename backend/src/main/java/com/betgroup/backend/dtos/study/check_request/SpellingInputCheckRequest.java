package com.betgroup.backend.dtos.study.check_request;

import lombok.Data;

@Data
public class SpellingInputCheckRequest {
    private String word;
    private String currentInput;
    private String nextLetter;
}
