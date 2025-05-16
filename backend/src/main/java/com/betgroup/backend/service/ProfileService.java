package com.betgroup.backend.service;

import com.betgroup.backend.dtos.Profile;
import com.betgroup.backend.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserService userService;
    private final AvatarStorageService avatarStorageService;
    private final MessageSource messageSource;

    public ResponseEntity<Profile> getProfile(Authentication authentication) {
        String userEmail = authentication.getName();
        User user = userService.findByEmail(userEmail).orElseThrow(
                () -> new UsernameNotFoundException(
                        messageSource.getMessage("error.email.exists", null, LocaleContextHolder.getLocale())
                ));

        Profile profile = new Profile(
                user.getLanguage(),
                getSupportedLanguages(),
                user.getLogin(),
                user.getEmail(),
                String.valueOf(user.getId()),
                user.getAvatarUrl(),
                user.getLastDateTraining()
        );

        return ResponseEntity.ok(profile);
    }

    private Map<String, String> getSupportedLanguages() {
        Map<String, String> langs = new HashMap<>();
        langs.put("ru", "Русский");
        langs.put("en", "English");

        return langs;
    }


    public ResponseEntity<?> uploadAvatar(MultipartFile file, Principal principal){
        String userEmail = principal.getName();
        User user = userService.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.email.exists", null, LocaleContextHolder.getLocale())
                ));

        String avatarUrl = avatarStorageService.storeAvatar(file, user.getAvatarUrl());
        user.setAvatarUrl(avatarUrl);
        userService.save(user);

        return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl));
    }

}