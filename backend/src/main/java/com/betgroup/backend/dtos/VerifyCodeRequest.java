package com.betgroup.backend.dtos;

import lombok.Data;

@Data
public class VerifyCodeRequest {
    private String email;
    private String code;
    private String language;
}
