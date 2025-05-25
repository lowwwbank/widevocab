package com.betgroup.backend.service;

import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WordsSearchService {
    private final YandexTranslateApiService yandexTranslateApiService;
    private final WordService wordService;
    private final AuthValidationService validationService;

    private record LanguageResolution(String enWord, String userLangWord) {}

    public ResponseEntity<WordsSearchResponse> getWordsSearch(CustomUserDetails userDetails, String query) {
        LanguageResolution resolution = resolveLanguages(query, userDetails.getSelectedLang());

        Optional<Word> optionalWord = wordService.getWord(userDetails.getUserId(), resolution.enWord());
        WordsSearchResponse.WordSuggestion suggestion = mapToSuggestion(resolution.enWord(), resolution.userLangWord(), optionalWord);

        WordsSearchResponse response = new WordsSearchResponse();
        response.setListWords(List.of(suggestion));
        return ResponseEntity.ok(response);
    }

    private LanguageResolution resolveLanguages(String query, String userLang) {
        String queryLang = yandexTranslateApiService.detectLanguage(query);
        validationService.validateLanguage(queryLang);
        String translation = yandexTranslateApiService.translate(query, queryLang, queryLang.equals("en") ? userLang : "en");
        String enWord = queryLang.equals("en") ? query : translation;
        String userLangWord = queryLang.equals("en") ? translation : query;
        return new LanguageResolution(enWord, userLangWord);
    }

    private WordsSearchResponse.WordSuggestion mapToSuggestion(String enWord, String userLangWord, Optional<Word> optionalWord) {
        WordsSearchResponse.WordSuggestion suggestion = new WordsSearchResponse.WordSuggestion();
        suggestion.setWord(enWord);
        suggestion.setTranslation(userLangWord);

        String state = optionalWord.map(w -> {
            String status = w.getStatus().toString().toLowerCase();
            return status.equals("new") ? "study" : status;
        }).orElse("new");

        suggestion.setState(state);
        return suggestion;
    }

}
