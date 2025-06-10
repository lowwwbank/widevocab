package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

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

    @DeleteMapping("/word")
    public ResponseEntity<SuccessApiResponse> deleteWord(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestParam String word, Locale locale){
        return dictionaryService.deleteWord(userDetails, word, locale);
    }

    @GetMapping("/word/examples")
    public ResponseEntity<WordExamplesDto> getWordExamples(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestParam String word) {
        return dictionaryService.getWordExamples(userDetails, word);
    }

    @PostMapping("/word/examples")
    public ResponseEntity<WordExamplesDto.Example> addWordExample(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                                   @RequestParam String word,
                                                                   @RequestBody WordExamplesDto.Example example) {
        return dictionaryService.addWordExample(userDetails, word, example);
    }

    @PutMapping("/word/translation")
    public ResponseEntity<ChangeTranslationResponse> changeTranslation(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestParam String word, @RequestBody AddTranslationRequest request){
        return dictionaryService.changeTranslation(userDetails, word, request);
    }

    @GetMapping("/word/audio")
    public ResponseEntity<WordAudio> getAudio(@RequestParam String word) {
        return dictionaryService.getAudio(word);
    }

    @GetMapping("/word/audio/{audioId}")
    public ResponseEntity<?> getAudioFileById(@PathVariable Long audioId) {
        return dictionaryService.getAudioFileById(audioId);
    }
}
