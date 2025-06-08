package com.betgroup.backend.dtos.study.check_request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChooseAnswerCheckResponse {
    private boolean success;
    private String correctAnswer;
}
