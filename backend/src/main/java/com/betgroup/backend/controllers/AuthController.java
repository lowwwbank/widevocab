package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.ForgotPasswordRequest;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.ResetPasswordRequest;
import com.betgroup.backend.dtos.VerifyCodeRequest;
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
    public ResponseEntity<OkApiResponse> register(@RequestBody AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.register(req, request, response);
    }

    @PostMapping("/login")
    public ResponseEntity<OkApiResponse> login(@RequestBody AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.login(req, request, response);
    }

    @PostMapping("/verify-code")
    public ResponseEntity<OkApiResponse> verifyCode(@RequestBody VerifyCodeRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.verifyCode(req, request, response);
    }

    @PostMapping("/resend-code")
    public ResponseEntity<OkApiResponse> resendCode(@RequestBody VerifyCodeRequest req) {
        return authService.resendCode(req);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<OkApiResponse> forgotPassword(@RequestBody ForgotPasswordRequest req) {
        return authService.forgotPassword(req);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<OkApiResponse> resetPassword(@RequestBody ResetPasswordRequest req) {
        return authService.resetPassword(req);
    }
}
