package com.betgroup.backend.dtos;

import lombok.Data;

@Data
public class WordStateChange {
    private WordState state;
    private String translation;
}
