package com.betgroup.backend.dtos.study;

import lombok.Data;

import java.util.List;

@Data
public class SelectedWordsRequest {
    private List<WordDto> selectedWords;
}
