package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.SuccessApiResponse;
import com.betgroup.backend.dtos.WordStateChange;
import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.WordsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordsController {
    private final WordsService wordsService;

    @GetMapping("/search")
    public ResponseEntity<WordsSearchResponse> getWordsSearch(@AuthenticationPrincipal CustomUserDetails userDetails, String query) {
        return wordsService.getWordsSearch(userDetails, query);
    }

    @PostMapping("/add-study")
    public ResponseEntity<SuccessApiResponse> changeWordStatus(@AuthenticationPrincipal CustomUserDetails userDetails, String query, @RequestBody WordStateChange wordState) {
        return wordsService.changeWordStatus(userDetails, query, wordState);
    }

    @PostMapping("/add-translate")
    public ResponseEntity<SuccessApiResponse> addTranslation(@AuthenticationPrincipal CustomUserDetails userDetails, String query, String translation) {
        return wordsService.addTranslation(userDetails, query, translation);
    }
}
