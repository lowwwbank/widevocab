package com.betgroup.backend.dtos.study.check_request;

import lombok.Data;

@Data
public class ChooseAnswerCheckRequest {
    private String word;
    private String selectedOptions;
}
