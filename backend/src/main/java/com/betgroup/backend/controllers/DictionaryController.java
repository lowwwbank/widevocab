package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dictionary")
@RequiredArgsConstructor
public class DictionaryController {
    private final DictionaryService dictionaryService;


    @GetMapping("/list")
    public ResponseEntity<DictionaryListResponse> getDictionary(
            @RequestParam int offset,
            @RequestParam int limit,
            @RequestParam(defaultValue = "status") String sortBy,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return dictionaryService.getDictionary(offset, limit, sortBy, userDetails);
    }


    @GetMapping("/word/audio")
    public ResponseEntity<WordAudio> getAudio(@RequestParam String word) {
        return dictionaryService.getAudio(word);
    }
}
