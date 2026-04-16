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
import org.apache.commons.lang3.StringUtils;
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
    private final LocaleService localeService;

    private record LanguageResolution(String studyLangWord, String userLangWord) {}

    /**
     * Ищет слово в словаре пользователя по тексту на изучаемом языке и языковой паре.
     *
     * @param userId        идентификатор пользователя
     * @param studyLangWord слово на изучаемом языке
     * @param studyLanguage код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return Optional со словом или пустой
     */
    public Optional<Word> findByStudyLangWord(Long userId, String studyLangWord, String studyLanguage, String nativeLanguage) {
        return wordRepository.findStudyWord(userId, studyLangWord, studyLanguage, nativeLanguage);
    }

    /**
     * Ищет слово по идентификатору записи с проверкой принадлежности пользователю и языковой паре.
     *
     * @param userId         идентификатор пользователя
     * @param wordId         идентификатор записи слова
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return Optional со словом или пустой, если слово не принадлежит пользователю либо паре языков
     */
    public Optional<Word> findByIdForUser(Long userId, Long wordId, String studyLanguage, String nativeLanguage) {
        return wordRepository.findById(wordId)
                .filter(w -> w.getUserId().equals(userId)
                        && w.getStudyLanguage().equals(studyLanguage)
                        && w.getNativeLanguage().equals(nativeLanguage));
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
     * Ищет слово в словаре пользователя по тексту на родном языке и языковой паре.
     *
     * @param userId         идентификатор пользователя
     * @param userLangWord   слово на родном языке
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return Optional со словом или пустой
     */
    public Optional<Word> findByUserLangWord(Long userId, String userLangWord, String studyLanguage, String nativeLanguage) {
        return wordRepository.findByTranslation(userId, userLangWord, studyLanguage, nativeLanguage);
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
     * Если в словаре есть несколько записей с одинаковым studyLangWord (разные переводы),
     * возвращает отдельный WordSuggestion для каждой. Если записей нет — один с state=NEW.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param query       поисковый запрос
     * @return результаты поиска с найденными словами
     */
    public ResponseEntity<WordsSearchResponse> getWordsSearch(CustomUserDetails userDetails, String query) {
        log.debug("Поиск слова '{}' для пользователя id: {}", query, userDetails.getUserId());
        LanguageResolution resolution = resolveLanguages(query, userDetails.getNativeLanguage(), userDetails.getStudyLanguage());

        List<Word> existingWords = wordRepository.findAllStudyWords(
                userDetails.getUserId(), resolution.studyLangWord(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage());

        List<WordsSearchResponse.WordSuggestion> suggestions;
        if (existingWords.isEmpty()) {
            suggestions = List.of(mapToSuggestion(resolution.studyLangWord(), resolution.userLangWord(), Optional.empty()));
        } else {
            suggestions = existingWords.stream()
                    .map(w -> mapToSuggestion(w.getStudyLangWord(), w.getUserLangWord(), Optional.of(w)))
                    .toList();
        }

        WordsSearchResponse response = new WordsSearchResponse();
        response.setListWords(suggestions);
        return ResponseEntity.ok(response);
    }

    /**
     * Изменяет статус изучения слова. Если точное совпадение (studyLangWord + userLangWord)
     * найдено — обновляет статус. Иначе создаёт новую запись (в т.ч. второй перевод того же слова).
     *
     * @param userDetails    данные аутентифицированного пользователя
     * @param query          слово для изменения статуса
     * @param wordStateChange новый статус и опциональный перевод
     * @return результат операции
     */
    public ResponseEntity<OkApiResponse> changeWordStatus(CustomUserDetails userDetails, String query, WordStateChange wordStateChange) {
        String studyLang = userDetails.getStudyLanguage();
        String nativeLang = userDetails.getNativeLanguage();

        if (!yandexApiService.detectLanguage(query).equals(studyLang)) {
            throw new UnsupportedLanguageException();
        }

        WordStatus status = mapState(wordStateChange.getState());

        String resolvedTranslation = StringUtils.isNotBlank(wordStateChange.getTranslation())
                ? wordStateChange.getTranslation()
                : yandexApiService.translate(query, studyLang, nativeLang);

        Optional<Word> exact = wordRepository.findExactMatch(
                        userDetails.getUserId(), query, resolvedTranslation, studyLang, nativeLang);

        if (exact.isPresent()) {
            Word existingWord = exact.get();
            existingWord.setStatus(status);
            save(existingWord);
            log.info("Статус слова id: {} изменён на {} для пользователя id: {}", existingWord.getId(), status, userDetails.getUserId());
        } else {
            WordAudio audio = localeService.hasBackendTts(studyLang)
                    ? wordAudioService.getAudio(query, studyLang)
                    : null;

            Word newWord = new Word();
            newWord.setUserId(userDetails.getUserId());
            newWord.setStudyLangWord(query);
            newWord.setUserLangWord(resolvedTranslation);
            newWord.setStudyLanguage(studyLang);
            newWord.setNativeLanguage(nativeLang);
            newWord.setStatus(status);
            newWord.setWordAudio(audio);
            newWord.setRepeatCount(0);
            newWord.setCreatedAt(Instant.now());

            userDictionaryStatsService.addNewWord(userDetails.getUserId());

            save(newWord);
            log.info("Новая запись словаря id: {} создана для пользователя id: {}, статус: {}", newWord.getId(), userDetails.getUserId(), status);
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

        Word word = findByStudyLangWord(userDetails.getUserId(), query,
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage())
                .orElseThrow(WordNotFoundException::new);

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

    private LanguageResolution resolveLanguages(String query, String nativeLang, String studyLang) {
        String queryLang = yandexApiService.detectLanguage(query);

        String studyLangWord;
        String userLangWord;

        if (queryLang.equals(studyLang)) {
            studyLangWord = query;
            userLangWord = yandexApiService.translate(query, studyLang, nativeLang);
        } else {
            userLangWord = queryLang.equals(nativeLang) ? query
                    : yandexApiService.translate(query, queryLang, nativeLang);
            studyLangWord = yandexApiService.translate(query, queryLang, studyLang);
        }

        return new LanguageResolution(studyLangWord, userLangWord);
    }

    private WordsSearchResponse.WordSuggestion mapToSuggestion(String enWord, String userLangWord, Optional<Word> optionalWord) {
        WordsSearchResponse.WordSuggestion suggestion = new WordsSearchResponse.WordSuggestion();
        suggestion.setWord(enWord);
        suggestion.setTranslation(userLangWord);

        if (optionalWord.isPresent()) {
            suggestion.setId(optionalWord.get().getId());
            suggestion.setState(mapStatus(optionalWord.get().getStatus()));
        } else {
            suggestion.setState(WordState.NEW);
        }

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
