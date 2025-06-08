package com.betgroup.backend.dtos.study.check_request;

import lombok.Data;

@Data
public class MakePairsCheckRequest {
    private String word;
    private String translation;
}
