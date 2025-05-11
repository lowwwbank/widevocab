package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.AuthResponse;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authManager;
    private final UserService userService;
    private final MessageSource messageSource;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest req, HttpServletRequest request) {
        Locale locale = Locale.forLanguageTag(req.getLanguage());

        if (userService.findByEmail(req.getEmail()).isPresent()) {
            AuthResponse response = new AuthResponse(false, messageSource.getMessage("error.email.exists", null, locale));
            return ResponseEntity.badRequest().body(response);
        }

        User user = userService.register(req.getLogin(), req.getEmail(), req.getPassword(), req.getLanguage());

        // авторизация после регистрации
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword());
        Authentication auth = authManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(auth);

        // создать сессию и установить куку
        request.getSession(true);

        ResponseCookie cookie = ResponseCookie.from("sessionId", request.getSession().getId())
                .path("/")
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .maxAge(Integer.MAX_VALUE)
                .build();

        AuthResponse response = new AuthResponse(true, null);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }



    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody AuthRequest req, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        Locale locale = Locale.forLanguageTag(req.getLanguage());

        try {
            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword());
            Authentication auth = authManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(auth);

            request.getSession(true);

            ResponseCookie cookie = ResponseCookie.from("sessionId", request.getSession().getId())
                    .path("/")
                    .httpOnly(true)
                    .secure(true)
                    .sameSite("Lax")
                    .maxAge(Integer.MAX_VALUE)
                    .build();

            response.put("ok", true);
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(response);

        } catch (AuthenticationException ex) {
            response.put("ok", false);
            response.put("errorMessage", messageSource.getMessage("error.auth.failed", null, locale));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

}
