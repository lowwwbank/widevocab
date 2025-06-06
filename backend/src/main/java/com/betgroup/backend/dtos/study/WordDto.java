package com.betgroup.backend.dtos.study;

import lombok.Data;

@Data
public class WordDto {
    private String word;
    private String translation;
    private String audio;
}
