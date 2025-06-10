package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.study.SelectedWordsRequest;
import com.betgroup.backend.dtos.study.check_request.*;
import com.betgroup.backend.dtos.study.help_request.ListenWordHelpRequest;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.StudyService;
import com.betgroup.backend.service.StudySessionService;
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
    private final StudySessionService studySessionService;

    @GetMapping("/next-screen")
    public ResponseEntity<?> nextScreen(@AuthenticationPrincipal CustomUserDetails userDetails, Locale locale) {
        return studyService.getNextScreen(userDetails, false, locale);
    }

    @PostMapping("/add-word/selected")
    public ResponseEntity<?> addWordsToStudy(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody SelectedWordsRequest selectedWords) {
        return studyService.addWordsToStudy(userDetails, selectedWords);
    }

    @GetMapping("/add-word/next-list")
    public ResponseEntity<?> getNextList(@AuthenticationPrincipal CustomUserDetails userDetails){
        return studyService.getNextList(userDetails);
    }

    @PostMapping("/remember-word/check")
    public ResponseEntity<?> checkRememberWord(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody RememberWordCheckRequest request){
        return studyService.checkRememberWord(userDetails, request);
    }

    @PostMapping("/choose-answer/check")
    public ResponseEntity<?> checkChooseAnswer(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody ChooseAnswerCheckRequest request) {
        return studyService.checkChooseAnswer(userDetails, request);
    }

    @PostMapping("/spelling-input/check")
    public ResponseEntity<?> checkSpellingInput(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody SpellingInputCheckRequest request) {
        return studyService.checkSpellingInput(userDetails, request);
    }

    @PostMapping("/listen-word/check")
    public ResponseEntity<?> checkListenWord(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody ListenWordCheckRequest request) {
        return studyService.checkListenWord(userDetails, request);
    }

    @PostMapping("/listen-word/help")
    public ResponseEntity<?> getListenWordHelp(@RequestBody ListenWordHelpRequest request) {
        return studyService.getListenWordHelp(request);
    }

    @PostMapping("/make-pairs/check")
    public ResponseEntity<?> checkMakePairs(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody MakePairsCheckRequest request) {
        return studyService.checkMakePairs(userDetails, request);
    }

    @DeleteMapping("/session")
    public ResponseEntity<?> deleteStudySession(@AuthenticationPrincipal CustomUserDetails userDetails) {
        studySessionService.remove(userDetails.getUserId());
        return ResponseEntity.ok(new OkApiResponse());
    }
}
