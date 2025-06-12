package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.UserDictionaryStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/study-status")
@RequiredArgsConstructor
public class StudyStatusController {
    private final UserDictionaryStatsService userDictionaryStatsService;

    @GetMapping
    public ResponseEntity<StudyStatus> getStudyStatus(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return userDictionaryStatsService.getStudyStatus(userDetails);
    }
}
