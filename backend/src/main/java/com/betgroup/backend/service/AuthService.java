package com.betgroup.backend.service;

import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.SuccessApiResponse;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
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
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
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
    private final LocaleService localeService;

    public ResponseEntity<SuccessApiResponse> register(AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        if (!localeService.isSupported(req.getLanguage())) {
            throw new UnsupportedLanguageException();
        }

        Locale locale = Locale.forLanguageTag(req.getLanguage());

        if (userService.findByEmail(req.getEmail()).isPresent()) {
            SuccessApiResponse errorResponse = new SuccessApiResponse(false,
                    messageSource.getMessage("error.email.exists", null, locale));
            return ResponseEntity.badRequest().body(errorResponse);
        }

        userService.createNewUser(req);
        return authenticateAndCreateSession(req.getEmail(), req.getPassword(), request, response, locale);
    }

    public ResponseEntity<SuccessApiResponse> login(AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        if (!localeService.isSupported(req.getLanguage())) {
            throw new UnsupportedLanguageException();
        }

        Locale locale = Locale.forLanguageTag(req.getLanguage());

        try {
            return authenticateAndCreateSession(req.getEmail(), req.getPassword(), request, response, locale);
        } catch (AuthenticationException ex) {
            SuccessApiResponse errorResponse = new SuccessApiResponse(false,
                    messageSource.getMessage("error.auth.failed", null, locale));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    private ResponseEntity<SuccessApiResponse> authenticateAndCreateSession(String email, String rawPassword,
                                                                            HttpServletRequest request,
                                                                            HttpServletResponse response,
                                                                            Locale locale) {
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(email, rawPassword);
        Authentication auth = authManager.authenticate(token);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        request.getSession(true);
        securityContextRepository.saveContext(context, request, response);

        localeResolver.setLocale(request, response, locale);

        return ResponseEntity.ok(new SuccessApiResponse());
    }
}
