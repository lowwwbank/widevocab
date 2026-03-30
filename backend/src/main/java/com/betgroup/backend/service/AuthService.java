package com.betgroup.backend.service;

import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.ForgotPasswordRequest;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.ResetPasswordRequest;
import com.betgroup.backend.dtos.VerifyCodeRequest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final MessageSource messageSource;
    private final AuthenticationManager authManager;
    private final SecurityContextRepository securityContextRepository;
    private final LocaleResolver localeResolver;
    private final AuthValidationService authValidationService;
    private final EmailVerificationService emailVerificationService;
    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ResponseEntity<OkApiResponse> register(AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        authValidationService.validateEmail(req.getEmail());
        authValidationService.validatePassword(req.getPassword());
        authValidationService.validateLanguage(req.getLanguage());

        User user = userService.createNewUser(req);
        emailVerificationService.sendVerificationCode(user);

        return ResponseEntity.ok(new OkApiResponse());
    }

    @Transactional
    public ResponseEntity<OkApiResponse> verifyCode(VerifyCodeRequest req, HttpServletRequest request, HttpServletResponse response) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.user.not.found", null, locale)));
        }

        if (!emailVerificationService.verifyCode(user, req.getCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.invalid", null, locale)));
        }

        emailVerificationService.markAsVerified(user);
        return createVerifiedSession(user.getEmail(), request, response, locale);
    }

    public ResponseEntity<OkApiResponse> resendCode(VerifyCodeRequest req) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.user.not.found", null, locale)));
        }

        emailVerificationService.sendVerificationCode(user);
        return ResponseEntity.ok(new OkApiResponse());
    }

    public ResponseEntity<OkApiResponse> login(AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        authValidationService.validateLanguage(req.getLanguage());

        Locale locale = Locale.forLanguageTag(req.getLanguage());

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.failed", null, locale)));
        }

        if (!user.isEmailVerified()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.required", null, locale)));
        }

        try {
            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword());
            Authentication auth = authManager.authenticate(token);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            request.getSession(true);
            securityContextRepository.saveContext(context, request, response);
            localeResolver.setLocale(request, response, locale);

            return ResponseEntity.ok(new OkApiResponse());
        } catch (AuthenticationException ex) {
            OkApiResponse errorResponse = new OkApiResponse(false,
                    messageSource.getMessage("error.auth.failed", null, locale));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    public ResponseEntity<OkApiResponse> forgotPassword(ForgotPasswordRequest req) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            // Не раскрываем факт отсутствия пользователя — возвращаем успех
            return ResponseEntity.ok(new OkApiResponse());
        }

        if (!user.isEmailVerified()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.required", null, locale)));
        }

        emailVerificationService.sendPasswordResetCode(user);
        return ResponseEntity.ok(new OkApiResponse());
    }

    @Transactional
    public ResponseEntity<OkApiResponse> resetPassword(ResetPasswordRequest req) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.user.not.found", null, locale)));
        }

        if (!emailVerificationService.verifyCode(user, req.getCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.invalid", null, locale)));
        }

        authValidationService.validatePassword(req.getNewPassword());

        // Сначала мутируем объект, потом clearCode сохранит всё за один save
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        emailVerificationService.clearCode(user);

        return ResponseEntity.ok(new OkApiResponse());
    }

    private ResponseEntity<OkApiResponse> createVerifiedSession(String email,
                                                                HttpServletRequest request,
                                                                HttpServletResponse response,
                                                                Locale locale) {
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(token);
        SecurityContextHolder.setContext(context);

        request.getSession(true);
        securityContextRepository.saveContext(context, request, response);
        localeResolver.setLocale(request, response, locale);

        return ResponseEntity.ok(new OkApiResponse());
    }
}
