package com.betgroup.backend.dtos;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String name;
    private String email;
    private String password;
    private String selectLang;
}

