package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.Profile;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.UpdateProfileRequest;
import com.betgroup.backend.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.Locale;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<Profile> getProfile(Authentication authentication) {
        return profileService.getProfile(authentication);
    }

    @PutMapping
    public ResponseEntity<OkApiResponse> updateProfile(@RequestBody UpdateProfileRequest profileRequest, HttpServletRequest request, Principal principal, Locale locale) {
        return profileService.updateProfile(profileRequest, request, principal, locale);
    }

    @PostMapping("/avatar")
    public ResponseEntity<?> uploadAvatar(@RequestParam("file") MultipartFile file,
                                          Principal principal) {
        return profileService.uploadAvatar(file, principal);
    }

    @DeleteMapping
    public ResponseEntity<OkApiResponse> deleteProfile(Principal principal, HttpServletRequest request) {
        return profileService.deleteCurrentUser(principal, request);
    }

    @GetMapping("/exit")
    public ResponseEntity<OkApiResponse> exit(HttpServletRequest request, HttpServletResponse response) {
        return profileService.exit(request, response);
    }

}
