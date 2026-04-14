package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
    private UserService userService;

    @MockitoBean
    private YandexApiService yandexApiService;

    private CustomUserDetails userDetails;
    private User testUser;

    @BeforeEach
    void setUp() {
        wordRepository.deleteAll();

        testUser = createAndSaveUser();
        userDetails = new CustomUserDetails(testUser.getId(), testUser.getEmail(), testUser.getPassword(), "ru", "en");
    }

    @Nested
    @DisplayName("getWordsSearch")
    class GetWordsSearch {

        /**
         * Проверяет поиск английского слова, которого нет в словаре — возвращает статус NEW.
         */
        @Test
        @DisplayName("английское слово, не в словаре — переводит и возвращает NEW")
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
        }

        /**
         * Проверяет поиск слова, уже имеющегося в словаре — возвращает текущий статус.
         */
        @Test
        @DisplayName("слово уже в словаре — возвращает текущий статус LEARNING")
        @Transactional
        void searchWordAlreadyInDictionary() {
            createAndSaveWord("hello", "привет", WordStatus.LEARNING);

            when(yandexApiService.detectLanguage("hello")).thenReturn("en");
            when(yandexApiService.translate("hello", "en", "ru")).thenReturn("привет");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "hello");

            assertThat(response.getBody().getListWords().getFirst().getState()).isEqualTo(WordState.LEARNING);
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

            Optional<Word> savedWord = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(testUser.getId(), "world", "en", "ru");
            assertThat(savedWord).isPresent();
            assertThat(savedWord.get().getUserLangWord()).isEqualTo("мир");
            assertThat(savedWord.get().getStatus()).isEqualTo(WordStatus.NEW);
            assertThat(savedWord.get().getWordAudio()).isNotNull();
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

            wordsService.changeWordStatus(userDetails, "hello", stateChange);

            Word updated = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(testUser.getId(), "hello", "en", "ru").orElseThrow();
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

            Word saved = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(testUser.getId(), "sun", "en", "ru").orElseThrow();
            assertThat(saved.getUserLangWord()).isEqualTo("солнышко");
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

            Word updated = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(testUser.getId(), "cat", "en", "ru").orElseThrow();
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

    @Nested
    @DisplayName("getWord и вспомогательные методы")
    class HelperMethods {

        /**
         * Проверяет поиск слова в реальной БД.
         */
        @Test
        @DisplayName("getWord — находит слово в БД")
        @Transactional
        void getWordFindsInDb() {
            createAndSaveWord("cat", "кот", WordStatus.NEW);

            Optional<Word> result = wordsService.findByStudyLangWord(testUser.getId(), "cat", "en", "ru");

            assertThat(result).isPresent();
            assertThat(result.get().getStudyLangWord()).isEqualTo("cat");
        }

        /**
         * Проверяет поиск по переводу на родной язык.
         */
        @Test
        @DisplayName("findByUserLangWord — находит слово по переводу")
        @Transactional
        void findByUserLangWordFindsInDb() {
            createAndSaveWord("cat", "кот", WordStatus.NEW);

            Optional<Word> result = wordsService.findByUserLangWord(testUser.getId(), "кот", "en", "ru");

            assertThat(result).isPresent();
            assertThat(result.get().getStudyLangWord()).isEqualTo("cat");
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
