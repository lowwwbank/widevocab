package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Интеграционные тесты для {@link WordsService}.
 * Проверяют сквозные сценарии поиска, добавления и смены статуса слов
 * с реальной БД (Testcontainers). YandexApiService мокируется.
 */
@DisplayName("WordsService: интеграционные тесты")
class WordsServiceTestsIT extends BaseIntegrationTest {

    @Autowired
    private WordsService wordsService;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private AudioRepository audioRepository;

    @Autowired
    private UserService userService;

    @MockitoBean
    private YandexApiService yandexApiService;

    @MockitoBean
    private YandexDictionaryService yandexDictionaryService;

    private CustomUserDetails userDetails;
    private User testUser;

    @BeforeEach
    void setUp() {
        wordRepository.deleteAll();

        testUser = createAndSaveUser();
        userDetails = new CustomUserDetails(testUser.getId(), testUser.getEmail(), testUser.getPassword(), "ru", "en", Role.USER);

        lenient().when(yandexDictionaryService.lookupTranslations(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
    }

    @Nested
    @DisplayName("getWordsSearch")
    class GetWordsSearch {

        /**
         * Проверяет поиск английского слова, которого нет в словаре — возвращает статус NEW.
         */
        @Test
        @DisplayName("английское слово, не в словаре — переводит и возвращает NEW без id")
        @Transactional
        void searchEnglishWordNotInDictionary() {
            when(yandexApiService.detectLanguage("hello")).thenReturn("en");
            when(yandexApiService.translate("hello", "en", "ru")).thenReturn("привет");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "hello");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("hello");
            assertThat(suggestion.getTranslation()).isEqualTo("привет");
            assertThat(suggestion.getState()).isEqualTo(WordState.NEW);
            assertThat(suggestion.getId()).isNull();
        }

        /**
         * Слово уже в словаре — savedPair возвращается с id и текущим статусом, translate не вызывается.
         */
        @Test
        @DisplayName("слово уже в словаре — возвращает текущий статус LEARNING и id")
        @Transactional
        void searchWordAlreadyInDictionary() {
            Word savedWord = createAndSaveWord("hello", "привет", WordStatus.LEARNING);

            when(yandexApiService.detectLanguage("hello")).thenReturn("en");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "hello");

            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getState()).isEqualTo(WordState.LEARNING);
            assertThat(suggestion.getId()).isEqualTo(savedWord.getId());
        }

        /**
         * Проверяет поиск по слову на русском языке — переводит на английский.
         */
        @Test
        @DisplayName("русское слово — переводит на английский")
        @Transactional
        void searchRussianWord() {
            when(yandexApiService.detectLanguage("привет")).thenReturn("ru");
            when(yandexApiService.translate("привет", "ru", "en")).thenReturn("hello");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "привет");

            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("hello");
            assertThat(suggestion.getTranslation()).isEqualTo("привет");
        }

        /**
         * Проверяет, что при наличии слова с другим переводом возвращается NEW.
         */
        @Test
        @DisplayName("слово в словаре с другим переводом — возвращает NEW")
        @Transactional
        void searchWordWithDifferentTranslationReturnsNew() {
            createAndSaveWord("hello", "здравствуйте", WordStatus.LEARNING);

            when(yandexApiService.detectLanguage("привет")).thenReturn("ru");
            when(yandexApiService.translate("привет", "ru", "en")).thenReturn("hello");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "привет");

            List<WordsSearchResponse.WordSuggestion> suggestions = response.getBody().getListWords();
            assertThat(suggestions).hasSize(1);
            assertThat(suggestions.getFirst().getWord()).isEqualTo("hello");
            assertThat(suggestions.getFirst().getTranslation()).isEqualTo("привет");
            assertThat(suggestions.getFirst().getState()).isEqualTo(WordState.NEW);
            assertThat(suggestions.getFirst().getId()).isNull();
        }

        /**
         * Проверяет, что Dictionary с несколькими вариантами разворачивается в несколько suggestions,
         * причём найденная в БД пара получает id и текущий статус.
         */
        @Test
        @DisplayName("Dictionary вернул несколько вариантов — несколько suggestions, существующая пара с id")
        @Transactional
        void searchDictionaryReturnsMultipleVariantsExistingMatched() {
            Word existing = createAndSaveWord("fire", "огонь", WordStatus.LEARNING);

            when(yandexApiService.detectLanguage("fire")).thenReturn("en");
            when(yandexDictionaryService.lookupTranslations("fire", "en", "ru"))
                    .thenReturn(List.of("огонь", "пламя", "стрелять"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "fire");

            List<WordsSearchResponse.WordSuggestion> suggestions = response.getBody().getListWords();
            assertThat(suggestions).hasSize(3);
            assertThat(suggestions).extracting(WordsSearchResponse.WordSuggestion::getWord)
                    .containsOnly("fire");
            assertThat(suggestions).extracting(WordsSearchResponse.WordSuggestion::getTranslation)
                    .containsExactly("огонь", "пламя", "стрелять");
            assertThat(suggestions.get(0).getId()).isEqualTo(existing.getId());
            assertThat(suggestions.get(0).getState()).isEqualTo(WordState.LEARNING);
            assertThat(suggestions.get(1).getId()).isNull();
            assertThat(suggestions.get(1).getState()).isEqualTo(WordState.NEW);
            assertThat(suggestions.get(2).getId()).isNull();
            assertThat(suggestions.get(2).getState()).isEqualTo(WordState.NEW);
        }
    }

    @Nested
    @DisplayName("changeWordStatus")
    class ChangeWordStatus {

        /**
         * Проверяет создание нового слова в БД при смене статуса несуществующего слова.
         */
        @Test
        @DisplayName("новое слово — создаёт запись в БД с переводом и аудио")
        @Transactional
        void changeStatusCreatesNewWordInDb() {
            when(yandexApiService.detectLanguage("world")).thenReturn("en");
            when(yandexApiService.translate("world", "en", "ru")).thenReturn("мир");
            when(yandexApiService.synthesizeWord("world", "en")).thenReturn(new byte[]{1, 2, 3});

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);

            ResponseEntity<OkApiResponse> response = wordsService.changeWordStatus(userDetails, "world", stateChange);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            List<Word> savedWords = wordRepository.findAllStudyWords(
                    testUser.getId(), "world", "en", "ru");
            assertThat(savedWords).hasSize(1);
            assertThat(savedWords.getFirst().getUserLangWord()).isEqualTo("мир");
            assertThat(savedWords.getFirst().getStatus()).isEqualTo(WordStatus.NEW);
            assertThat(savedWords.getFirst().getWordAudio()).isNotNull();
        }

        /**
         * Проверяет обновление статуса при точном совпадении studyLangWord + userLangWord.
         */
        @Test
        @DisplayName("существующий перевод — обновляет статус, одна запись в БД")
        @Transactional
        void changeWordStatusExistingTranslationUpdatesStatus() {
            createAndSaveWord("cell", "клетка", WordStatus.NEW);

            when(yandexApiService.detectLanguage("cell")).thenReturn("en");

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.LEARNING);
            stateChange.setTranslation("клетка");

            wordsService.changeWordStatus(userDetails, "cell", stateChange);

            List<Word> words = wordRepository.findAllStudyWords(
                    testUser.getId(), "cell", "en", "ru");
            assertThat(words).hasSize(1);
            assertThat(words.getFirst().getStatus()).isEqualTo(WordStatus.LEARNING);
        }

        /**
         * Проверяет создание второго перевода для уже существующего слова.
         */
        @Test
        @DisplayName("новый перевод существующего слова — INSERT второй записи")
        @Transactional
        void changeWordStatusNewTranslationInsertsNewRecord() {
            createAndSaveWord("cell", "клетка", WordStatus.NEW);

            when(yandexApiService.detectLanguage("cell")).thenReturn("en");
            when(yandexApiService.synthesizeWord("cell", "en")).thenReturn(new byte[]{1, 2, 3});

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);
            stateChange.setTranslation("камера");

            wordsService.changeWordStatus(userDetails, "cell", stateChange);

            List<Word> words = wordRepository.findAllStudyWords(
                    testUser.getId(), "cell", "en", "ru");
            assertThat(words).hasSize(2);
            assertThat(words).extracting(Word::getUserLangWord)
                    .containsExactlyInAnyOrder("клетка", "камера");
        }

        /**
         * Проверяет, что при translation=null Yandex возвращает уже существующий перевод → update.
         */
        @Test
        @DisplayName("translation=null, Yandex возвращает существующий перевод — update")
        @Transactional
        void changeWordStatusNoTranslationYandexReturnsExistingUpdates() {
            createAndSaveWord("cell", "клетка", WordStatus.NEW);

            when(yandexApiService.detectLanguage("cell")).thenReturn("en");
            when(yandexApiService.translate("cell", "en", "ru")).thenReturn("клетка");

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.LEARNING);

            wordsService.changeWordStatus(userDetails, "cell", stateChange);

            List<Word> words = wordRepository.findAllStudyWords(
                    testUser.getId(), "cell", "en", "ru");
            assertThat(words).hasSize(1);
            assertThat(words.getFirst().getStatus()).isEqualTo(WordStatus.LEARNING);
        }

        /**
         * Проверяет, что при translation=null Yandex возвращает новый перевод → insert.
         */
        @Test
        @DisplayName("translation=null, Yandex возвращает новый перевод — INSERT")
        @Transactional
        void changeWordStatusNoTranslationYandexReturnsNewInserts() {
            createAndSaveWord("cell", "клетка", WordStatus.NEW);

            when(yandexApiService.detectLanguage("cell")).thenReturn("en");
            when(yandexApiService.translate("cell", "en", "ru")).thenReturn("камера");
            when(yandexApiService.synthesizeWord("cell", "en")).thenReturn(new byte[]{1, 2, 3});

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);

            wordsService.changeWordStatus(userDetails, "cell", stateChange);

            List<Word> words = wordRepository.findAllStudyWords(
                    testUser.getId(), "cell", "en", "ru");
            assertThat(words).hasSize(2);
        }

        /**
         * Проверяет обновление статуса уже существующего слова в БД.
         */
        @Test
        @DisplayName("существующее слово — обновляет статус в БД")
        @Transactional
        void changeStatusUpdatesExistingWordInDb() {
            createAndSaveWord("hello", "привет", WordStatus.NEW);

            when(yandexApiService.detectLanguage("hello")).thenReturn("en");

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.LEARNED);
            stateChange.setTranslation("привет");

            wordsService.changeWordStatus(userDetails, "hello", stateChange);

            Word updated = wordRepository.findStudyWord(testUser.getId(), "hello", "en", "ru").orElseThrow();
            assertThat(updated.getStatus()).isEqualTo(WordStatus.LEARNED);
        }

        /**
         * Проверяет, что не-английское слово вызывает UnsupportedLanguageException.
         */
        @Test
        @DisplayName("не английское слово — выбрасывает UnsupportedLanguageException")
        @Transactional
        void changeStatusNonEnglishThrows() {
            when(yandexApiService.detectLanguage("привет")).thenReturn("ru");

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);

            assertThatThrownBy(() -> wordsService.changeWordStatus(userDetails, "привет", stateChange))
                    .isInstanceOf(UnsupportedLanguageException.class);
        }

        /**
         * Проверяет, что при наличии перевода в запросе он используется вместо автоперевода.
         */
        @Test
        @DisplayName("перевод в запросе — использует его, а не Yandex API")
        @Transactional
        void changeStatusUsesProvidedTranslation() {
            when(yandexApiService.detectLanguage("sun")).thenReturn("en");
            when(yandexApiService.synthesizeWord("sun", "en")).thenReturn(new byte[]{1, 2, 3});

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);
            stateChange.setTranslation("солнышко");

            wordsService.changeWordStatus(userDetails, "sun", stateChange);

            List<Word> words = wordRepository.findAllStudyWords(
                    testUser.getId(), "sun", "en", "ru");
            assertThat(words).hasSize(1);
            assertThat(words.getFirst().getUserLangWord()).isEqualTo("солнышко");
        }
    }

    @Nested
    @DisplayName("addTranslation")
    class AddTranslation {

        /**
         * Проверяет обновление перевода существующего слова в реальной БД.
         */
        @Test
        @DisplayName("слово найдено — обновляет перевод в БД")
        @Transactional
        void addTranslationUpdatesInDb() {
            createAndSaveWord("cat", "кот", WordStatus.NEW);

            ResponseEntity<OkApiResponse> response = wordsService.addTranslation(userDetails, "cat", "котик");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            Word updated = wordRepository.findStudyWord(testUser.getId(), "cat", "en", "ru").orElseThrow();
            assertThat(updated.getUserLangWord()).isEqualTo("котик");
        }

        /**
         * Проверяет, что пустой query вызывает ResponseStatusException.
         */
        @Test
        @DisplayName("пустой query — выбрасывает ResponseStatusException")
        @Transactional
        void addTranslationEmptyQueryThrows() {
            assertThatThrownBy(() -> wordsService.addTranslation(userDetails, "", "test"))
                    .isInstanceOf(ResponseStatusException.class);
        }

        /**
         * Проверяет, что несуществующее слово вызывает WordNotFoundException.
         */
        @Test
        @DisplayName("слово не найдено — выбрасывает WordNotFoundException")
        @Transactional
        void addTranslationNotFoundThrows() {
            assertThatThrownBy(() -> wordsService.addTranslation(userDetails, "nonexistent", "test"))
                    .isInstanceOf(WordNotFoundException.class);
        }
    }


    private User createAndSaveUser() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setLogin("testuser");
        authRequest.setEmail("wordstest_" + System.nanoTime() + "@test.com");
        authRequest.setPassword("TestPass1!");
        authRequest.setLanguage("ru");

        return userService.createNewUser(authRequest);
    }

    private Word createAndSaveWord(String studyLangWord, String userLangWord, WordStatus status) {
        WordAudio audio = new WordAudio();
        audio.setAudioData(new byte[]{1, 2, 3});
        audio.setFormat("mp3");
        audio.setDuration(1.0);
        audio = audioRepository.save(audio);

        Word word = new Word();
        word.setUserId(testUser.getId());
        word.setStudyLangWord(studyLangWord);
        word.setUserLangWord(userLangWord);
        word.setStudyLanguage("en");
        word.setNativeLanguage("ru");
        word.setStatus(status);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());
        word.setWordAudio(audio);

        return wordRepository.save(word);
    }
}
