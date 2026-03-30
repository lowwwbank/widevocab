package com.betgroup.backend.service;

import com.betgroup.backend.dtos.Profile;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.UpdateProfileRequest;
import com.betgroup.backend.entities.User;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserService userService;
    private final AvatarStorageService avatarStorageService;
    private final LocaleService localeService;
    private final MessageSource messageSource;
    private final PasswordEncoder passwordEncoder;
    private final AuthValidationService authValidationService;
    private final WordsService wordsService;

    public ResponseEntity<Profile> getProfile(Authentication authentication) {
        String userEmail = authentication.getName();
        User user = userService.findUserOptionalByEmail(userEmail).orElseThrow(
                () -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        Profile profile = new Profile(
                user.getLanguage(),
                localeService.getSupportedLanguages(),
                user.getLogin(),
                user.getEmail(),
                String.valueOf(user.getId()),
                user.getAvatarUrl(),
                user.getLastDateTraining()
        );

        return ResponseEntity.ok(profile);
    }

    public ResponseEntity<OkApiResponse> updateProfile(UpdateProfileRequest profileRequest, HttpServletRequest request, Principal principal, Locale locale) {
        String userEmail = principal.getName();
        User user = userService.findUserOptionalByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, locale)
                ));

        boolean sessionInvalidated = false;

        updateNameIfPresent(profileRequest, user);
        sessionInvalidated |= updateEmailIfPresent(profileRequest, user);
        sessionInvalidated |= updatePasswordIfPresent(profileRequest, user);
        updateLanguageIfPresent(profileRequest, user);

        userService.save(user);

        if (sessionInvalidated) {
            request.getSession().invalidate();
            SecurityContextHolder.clearContext();
        }

        return ResponseEntity.ok(new OkApiResponse());
    }

    private void updateNameIfPresent(UpdateProfileRequest request, User user) {
        if (isNotBlank(request.getName())) {
            user.setLogin(request.getName());
        }
    }

    private boolean updateEmailIfPresent(UpdateProfileRequest request, User user) {
        String newEmail = request.getEmail();
        if (isNotBlank(newEmail) && !newEmail.equals(user.getEmail())) {
            authValidationService.validateEmail(newEmail);
            user.setEmail(newEmail);
            return true;
        }
        return false;
    }

    private boolean updatePasswordIfPresent(UpdateProfileRequest request, User user) {
        String newPassword = request.getPassword();
        if (isNotBlank(newPassword)) {
            authValidationService.validatePassword(newPassword);
            user.setPassword(passwordEncoder.encode(newPassword));
            return true;
        }
        return false;
    }

    private void updateLanguageIfPresent(UpdateProfileRequest request, User user) {
        String lang = request.getSelectLang();
        if (!isNotBlank(lang)) return;
        authValidationService.validateLanguage(lang);
        user.setLanguage(lang);
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }


    public ResponseEntity<?> uploadAvatar(MultipartFile file, Principal principal){
        String userEmail = principal.getName();
        User user = userService.findUserOptionalByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        String avatarUrl = avatarStorageService.storeAvatar(file, user.getAvatarUrl());
        user.setAvatarUrl(avatarUrl);
        userService.save(user);

        return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl));
    }

    public ResponseEntity<OkApiResponse> deleteCurrentUser(Principal principal, HttpServletRequest request) {
        User user = userService.findUserOptionalByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        avatarStorageService.deleteAvatar(user.getAvatarUrl());
        userService.deleteUser(user);
        wordsService.deleteAll(user.getId());

        request.getSession().invalidate();
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(new OkApiResponse());
    }

    public ResponseEntity<OkApiResponse> exit(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();

        Cookie cookie = new Cookie("JSESSIONID", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.ok(new OkApiResponse());

    }
}