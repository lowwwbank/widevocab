package com.betgroup.backend.dtos.study;

import lombok.Data;

@Data
public class MainScreenResponse {
    private String screenType;

    public MainScreenResponse() {
        this.screenType = "main";
    }
}
