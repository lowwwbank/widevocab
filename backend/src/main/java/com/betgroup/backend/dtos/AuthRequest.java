package com.betgroup.backend.dtos;

import lombok.Data;

@Data
public class AuthRequest {
    private String login;
    private String email;
    private String password;
    private String language;
}
