package com.betgroup.backend.service;

import com.betgroup.backend.dtos.SuccessApiResponse;
import com.betgroup.backend.dtos.WordState;
import com.betgroup.backend.dtos.WordStateChange;
import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.UnsupportedStateException;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WordsSearchService {
    private final YandexTranslateApiService yandexTranslateApiService;
    private final WordService wordService;
    private final AuthValidationService validationService;
    private final UserService userService;

    private record LanguageResolution(String enWord, String userLangWord) {}

    public ResponseEntity<WordsSearchResponse> getWordsSearch(CustomUserDetails userDetails, String query) {
        LanguageResolution resolution = resolveLanguages(query, userDetails.getSelectedLang());

        Optional<Word> optionalWord = wordService.getWord(userDetails.getUserId(), resolution.enWord());
        WordsSearchResponse.WordSuggestion suggestion = mapToSuggestion(resolution.enWord(), resolution.userLangWord(), optionalWord);

        WordsSearchResponse response = new WordsSearchResponse();
        response.setListWords(List.of(suggestion));
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<SuccessApiResponse> changeWordStatus(CustomUserDetails userDetails, String query, WordStateChange wordStateChange) {
        if (!yandexTranslateApiService.detectLanguage(query).equals("en")) {
            throw new UnsupportedLanguageException();
        }

        WordStatus status = mapState(wordStateChange.getState());

        Optional<Word> optionalWord = wordService.getWord(userDetails.getUserId(), query);

        if (optionalWord.isPresent()) {
            Word existingWord = optionalWord.get();
            existingWord.setStatus(status);
            wordService.save(existingWord);
        } else {
            String translation = yandexTranslateApiService.translate(query, "en", userDetails.getSelectedLang());
            WordAudio audio = yandexTranslateApiService.synthesizeWord(query);

            Word newWord = new Word();
            newWord.setUserId(userDetails.getUserId());
            newWord.setStudyLangWord(query);
            newWord.setUserLangWord(translation);
            newWord.setStatus(status);
            newWord.setWordAudio(audio);
            newWord.setRepeatCount(0);
            newWord.setCreatedAt(Instant.now());

            wordService.save(newWord);
        }

        return ResponseEntity.ok(new SuccessApiResponse());
    }


    private WordStatus mapState(WordState state) {
        return switch (state) {
            case STUDY -> WordStatus.NEW;
            case LEARNING -> WordStatus.LEARNING;
            case LEARNED -> WordStatus.LEARNED;
            default -> throw new UnsupportedStateException();
        };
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

        WordState state = optionalWord.isPresent() ? mapStatus(optionalWord.get().getStatus()) : WordState.NEW;

        suggestion.setState(state);
        return suggestion;
    }

    private WordState mapStatus(WordStatus status) {
        return switch (status){
            case NEW -> WordState.STUDY;
            case LEARNING -> WordState.LEARNING;
            case LEARNED -> WordState.LEARNED;
        };
    }
}
