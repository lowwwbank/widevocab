package com.betgroup.backend.controllers;

import com.betgroup.backend.service.TranslationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/translate/")
@RequiredArgsConstructor
public class TranslationController {
    private final TranslationService translationService;

    @GetMapping
    public ResponseEntity<?> getTranslation(String selectLang) {
        return translationService.getTranslation(selectLang);
    }


}
