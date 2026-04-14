package com.betgroup.backend.service;

import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.WordState;
import com.betgroup.backend.dtos.WordStateChange;
import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.UnsupportedStateException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для поиска слов и управления их статусом изучения.
 * Обеспечивает поиск, добавление слов на изучение, смену статуса и назначение переводов.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WordsService {
    private final YandexApiService yandexApiService;
    private final AuthValidationService validationService;
    private final WordAudioService wordAudioService;
    private final WordRepository wordRepository;
    private final UserDictionaryStatsService userDictionaryStatsService;

    private record LanguageResolution(String enWord, String userLangWord) {}

    /**
     * Ищет слово в словаре пользователя по тексту на изучаемом языке.
     *
     * @param userId       идентификатор пользователя
     * @param studyLangWord слово на изучаемом языке
     * @return Optional со словом или пустой
     */
    public Optional<Word> findByStudyLangWord(Long userId, String studyLangWord) {
        return wordRepository.findByUserIdAndStudyLangWordIgnoreCase(userId, studyLangWord);
    }

    /**
     * Сохраняет слово в базу данных.
     *
     * @param word слово для сохранения
     */
    public void save(Word word) {
        wordRepository.save(word);
    }

    /**
     * Ищет слово в словаре пользователя по тексту на родном языке.
     *
     * @param userId       идентификатор пользователя
     * @param userLangWord слово на родном языке
     * @return Optional со словом или пустой
     */
    public Optional<Word> findByUserLangWord(Long userId, String userLangWord) {
        return wordRepository.findByUserIdAndUserLangWordIgnoreCase(userId, userLangWord);
    }

    /**
     * Удаляет все слова пользователя.
     *
     * @param userId идентификатор пользователя
     */
    public void deleteAll(Long userId) {
        wordRepository.deleteAllById(userId);
        log.info("Все слова удалены для пользователя id: {}", userId);
    }

    /**
     * Выполняет поиск слов по запросу с определением языка и переводом.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param query       поисковый запрос
     * @return результаты поиска с найденными словами
     */
    public ResponseEntity<WordsSearchResponse> getWordsSearch(CustomUserDetails userDetails, String query) {
        log.debug("Поиск слова '{}' для пользователя id: {}", query, userDetails.getUserId());
        LanguageResolution resolution = resolveLanguages(query, userDetails.getSelectedLang());

        Optional<Word> optionalWord = findByStudyLangWord(userDetails.getUserId(), resolution.enWord());
        WordsSearchResponse.WordSuggestion suggestion = mapToSuggestion(resolution.enWord(), resolution.userLangWord(), optionalWord);

        WordsSearchResponse response = new WordsSearchResponse();
        response.setListWords(List.of(suggestion));
        return ResponseEntity.ok(response);
    }

    /**
     * Изменяет статус изучения слова. Если слово отсутствует в словаре — создаёт его.
     *
     * @param userDetails    данные аутентифицированного пользователя
     * @param query          слово для изменения статуса
     * @param wordStateChange новый статус и опциональный перевод
     * @return результат операции
     */
    public ResponseEntity<OkApiResponse> changeWordStatus(CustomUserDetails userDetails, String query, WordStateChange wordStateChange) {
        if (!yandexApiService.detectLanguage(query).equals("en")) {
            throw new UnsupportedLanguageException();
        }

        WordStatus status = mapState(wordStateChange.getState());

        Optional<Word> optionalWord = findByStudyLangWord(userDetails.getUserId(), query);

        if (optionalWord.isPresent()) {
            Word existingWord = optionalWord.get();
            existingWord.setStatus(status);
            save(existingWord);
            log.info("Статус слова '{}' изменён на {} для пользователя id: {}", query, status, userDetails.getUserId());
        } else {
            String translation = (wordStateChange.getTranslation() != null && !wordStateChange.getTranslation().isBlank())
                    ? wordStateChange.getTranslation()
                    : yandexApiService.translate(query, "en", userDetails.getSelectedLang());
            WordAudio audio = wordAudioService.getAudio(query);

            Word newWord = new Word();
            newWord.setUserId(userDetails.getUserId());
            newWord.setStudyLangWord(query);
            newWord.setUserLangWord(translation);
            newWord.setStatus(status);
            newWord.setWordAudio(audio);
            newWord.setRepeatCount(0);
            newWord.setCreatedAt(Instant.now());

            userDictionaryStatsService.addNewWord(userDetails.getUserId());

            save(newWord);
            log.info("Слово '{}' добавлено в словарь пользователя id: {} со статусом {}", query, userDetails.getUserId(), status);
        }

        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Добавляет пользовательский перевод для указанного слова.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param query       слово для добавления перевода
     * @param translation текст перевода
     * @return результат операции
     */
    public ResponseEntity<OkApiResponse> addTranslation(CustomUserDetails userDetails, String query, String translation) {
        if (query == null || query.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query must not be empty");
        }

        if (translation == null || translation.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Translation must not be empty");
        }

        Word word = findByStudyLangWord(userDetails.getUserId(), query).orElseThrow(WordNotFoundException::new);

        word.setUserLangWord(translation);
        save(word);

        log.info("Перевод обновлён для слова '{}' пользователя id: {}", query, userDetails.getUserId());
        return ResponseEntity.ok(new OkApiResponse());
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
        String queryLang = yandexApiService.detectLanguage(query);
        validationService.validateLanguage(queryLang);
        String translation = yandexApiService.translate(query, queryLang, queryLang.equals("en") ? userLang : "en");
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
