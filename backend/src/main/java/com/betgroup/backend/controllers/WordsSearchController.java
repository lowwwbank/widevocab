package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.WordsSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/words/search/")
@RequiredArgsConstructor
public class WordsSearchController {
    private final WordsSearchService wordsSearchService;

    @GetMapping
    public ResponseEntity<WordsSearchResponse> getWordsSearch(@AuthenticationPrincipal CustomUserDetails userDetails, String query) {
        return wordsSearchService.getWordsSearch(userDetails, query);
    }


}
