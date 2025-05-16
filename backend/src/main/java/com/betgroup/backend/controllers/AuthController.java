package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.SuccessApiResponse;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<SuccessApiResponse> register(@RequestBody AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.register(req, request, response);
    }


    @PostMapping("/login")
    public ResponseEntity<SuccessApiResponse> login(@RequestBody AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.login(req, request, response);
    }

}
