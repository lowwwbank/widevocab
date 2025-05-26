package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.SuccessApiResponse;
import com.betgroup.backend.dtos.WordStateChange;
import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.WordsSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordsController {
    private final WordsSearchService wordsSearchService;

    @GetMapping("/search")
    public ResponseEntity<WordsSearchResponse> getWordsSearch(@AuthenticationPrincipal CustomUserDetails userDetails, String query) {
        return wordsSearchService.getWordsSearch(userDetails, query);
    }

    @PostMapping("/add-study")
    public ResponseEntity<SuccessApiResponse> changeWordStatus(@AuthenticationPrincipal CustomUserDetails userDetails, String query, @RequestBody WordStateChange wordState) {
        return wordsSearchService.changeWordStatus(userDetails, query, wordState);
    }

}
