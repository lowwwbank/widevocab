package com.betgroup.backend.controllers;

import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/study-repeat")
@RequiredArgsConstructor
public class StudyRepeatController {
    private final StudyService studyService;


    @GetMapping("/next-screen")
    public ResponseEntity<?> getNextScreen(@AuthenticationPrincipal CustomUserDetails userDetails){
        return studyService.getNextScreenRepeat(userDetails);
    }


}
