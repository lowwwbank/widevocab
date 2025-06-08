package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.study.SelectedWordsRequest;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
public class StudyController {
    private final StudyService studyService;

    @GetMapping("/next-screen")
    public ResponseEntity<?> nextScreen(@AuthenticationPrincipal CustomUserDetails userDetails, Locale locale) {
        return studyService.getNextScreen(userDetails, locale);
    }

    @PostMapping("/add-word/selected")
    public ResponseEntity<?> addWordsToStudy(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody SelectedWordsRequest selectedWords) {
        return studyService.addWordsToStudy(userDetails, selectedWords);
    }
}
