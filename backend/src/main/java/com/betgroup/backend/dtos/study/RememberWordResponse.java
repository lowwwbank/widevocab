package com.betgroup.backend.dtos.study;

import lombok.Data;
import java.util.List;

@Data
public class RememberWordResponse {
    private String screenType;
    private List<WordDto> words;
}
