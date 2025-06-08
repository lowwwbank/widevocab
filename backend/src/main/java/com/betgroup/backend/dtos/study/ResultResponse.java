package com.betgroup.backend.dtos.study;


import lombok.Data;

@Data
public class ResultResponse {
    private String screenType;
    private String motivationalPhrase;

    public ResultResponse(String motivationalPhrase) {
        this.screenType = "result";
        this.motivationalPhrase = motivationalPhrase;
    }
}
