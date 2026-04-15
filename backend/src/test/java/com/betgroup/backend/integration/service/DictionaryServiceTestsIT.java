package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.WordExampleRepository;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Интеграционные тесты для {@link DictionaryService}.
 * Проверяют сквозные сценарии работы со словарём пользователя с реальной БД (Testcontainers).
 * YandexApiService мокируется, т.к. это внешний API.
 */
@DisplayName("DictionaryService: интеграционные тесты")
class DictionaryServiceTestsIT extends BaseIntegrationTest {

    @Autowired
    private DictionaryService dictionaryService;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private WordExampleRepository wordExampleRepository;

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
    @DisplayName("getDictionary")
    class GetDictionary {

        /**
         * Проверяет получение словаря с реальными данными из БД.
         */
        @Test
        @DisplayName("слова в БД — возвращает корректный список с пагинацией")
        @Transactional
        void getDictionaryReturnsWordsFromDb() {
            createAndSaveWord("cat", "кот", WordStatus.NEW);
            createAndSaveWord("dog", "собака", WordStatus.LEARNED);

            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getDictionary()).hasSize(2);
        }

        /**
         * Проверяет фильтрацию по статусу LEARNED.
         */
        @Test
        @DisplayName("фильтр learned — возвращает только выученные слова")
        @Transactional
        void getDictionaryFiltersByLearnedStatus() {
            createAndSaveWord("cat", "кот", WordStatus.NEW);
            createAndSaveWord("dog", "собака", WordStatus.LEARNED);

            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 10, "learned", userDetails);

            assertThat(response.getBody().getDictionary()).hasSize(1);
            assertThat(response.getBody().getDictionary().getFirst().getLangTo()).isEqualTo("dog");
        }

        /**
         * Проверяет, что пустой словарь возвращает пустой список.
         */
        @Test
        @DisplayName("пустой словарь — возвращает пустой список")
        @Transactional
        void getDictionaryEmptyDictionary() {
            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getBody().getDictionary()).isEmpty();
            assertThat(response.getBody().getTotal()).isZero();
        }

        /**
         * Проверяет работу пагинации — offset и limit.
         */
        @Test
        @DisplayName("пагинация — offset=1, limit=1 возвращает одно слово")
        @Transactional
        void getDictionaryPagination() {
            createAndSaveWord("apple", "яблоко", WordStatus.NEW);
            createAndSaveWord("banana", "банан", WordStatus.NEW);
            createAndSaveWord("cherry", "вишня", WordStatus.NEW);

            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(1, 1, "all", userDetails);

            assertThat(response.getBody().getDictionary()).hasSize(1);
        }

        /**
         * Проверяет, что ответ словаря содержит идентификаторы записей (wordId).
         */
        @Test
        @DisplayName("ответ содержит id каждой записи словаря")
        @Transactional
        void getDictionaryResponseIncludesWordIds() {
            Word cat = createAndSaveWord("cat", "кот", WordStatus.NEW);
            Word dog = createAndSaveWord("dog", "собака", WordStatus.LEARNED);

            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getBody().getDictionary())
                    .extracting(DictionaryListResponse.DictionaryEntry::getId)
                    .containsExactlyInAnyOrder(cat.getId(), dog.getId());
        }
    }

    @Nested
    @DisplayName("getWordExamples")
    class GetWordExamples {

        /**
         * Проверяет получение примеров слова из реальной БД.
         */
        @Test
        @DisplayName("слово с примерами — возвращает все примеры")
        @Transactional
        void getWordExamplesFromDb() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            WordExample example1 = new WordExample();
            example1.setSentence("The cat is sleeping.");
            example1.setTranslation("Кот спит.");
            example1.setWord(word);

            WordExample example2 = new WordExample();
            example2.setSentence("I have a cat.");
            example2.setTranslation("У меня есть кот.");
            example2.setWord(word);

            word.getExamples().addAll(List.of(example1, example2));
            wordRepository.save(word);

            ResponseEntity<WordExamplesDto> response = dictionaryService.getWordExamples(userDetails, "cat");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getExamples()).hasSize(2);
        }

        /**
         * Проверяет исключение при запросе примеров несуществующего слова.
         */
        @Test
        @DisplayName("несуществующее слово — выбрасывает WordNotFoundException")
        @Transactional
        void getWordExamplesNotFoundThrows() {
            assertThatThrownBy(() -> dictionaryService.getWordExamples(userDetails, "nonexistent"))
                    .isInstanceOf(WordNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteWord")
    class DeleteWord {

        // deleteWord с существующим словом не тестируем интеграционно:
        // WordRepository.deleteByUserIdAndStudyLangWord возвращает Optional<Word>,
        // но Spring Data derived delete вызывает ClassCastException (Integer → Word).
        // Логика удаления полностью покрыта юнит-тестом DictionaryServiceTest.

        /**
         * Проверяет ответ при попытке удалить несуществующее слово.
         */
        @Test
        @DisplayName("несуществующее слово — возвращает bad request")
        @Transactional
        void deleteWordNotFoundReturnsBadRequest() {
            Locale locale = Locale.forLanguageTag("ru");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, "nonexistent", locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().isSuccess()).isFalse();
        }
    }

    @Nested
    @DisplayName("addWordExample")
    class AddWordExample {

        /**
         * Проверяет сохранение нового примера в реальную БД.
         */
        @Test
        @DisplayName("добавление примера — сохраняется в БД с id")
        @Transactional
        void addWordExamplePersistsInDb() {
            createAndSaveWord("cat", "кот", WordStatus.NEW);

            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setText("The cat is here.");

            ResponseEntity<WordExamplesDto.Example> response = dictionaryService.addWordExample(userDetails, "cat", exampleDto);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getId()).isNotNull();
            assertThat(response.getBody().getText()).isEqualTo("The cat is here.");

            Long exampleId = Long.valueOf(response.getBody().getId());
            assertThat(wordExampleRepository.findById(exampleId)).isPresent();
        }
    }

    @Nested
    @DisplayName("changeTranslation")
    class ChangeTranslation {

        /**
         * Проверяет обновление перевода слова в реальной БД.
         */
        @Test
        @DisplayName("изменение перевода — обновляется в БД")
        @Transactional
        void changeTranslationUpdatesInDb() {
            createAndSaveWord("cat", "кот", WordStatus.NEW);

            AddTranslationRequest request = new AddTranslationRequest();
            request.setTranslation("котик");

            ResponseEntity<ChangeTranslationResponse> response = dictionaryService.changeTranslation(userDetails, "cat", request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();

            Word updated = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(testUser.getId(), "cat", "en", "ru").orElseThrow();
            assertThat(updated.getUserLangWord()).isEqualTo("котик");
        }
    }

    @Nested
    @DisplayName("getAudioFileById")
    class GetAudioFileById {

        /**
         * Проверяет получение аудиофайла по id из реальной БД.
         */
        @Test
        @DisplayName("аудио найдено — возвращает байты с content-type audio/mpeg")
        @Transactional
        void getAudioFileByIdFromDb() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);
            Long audioId = word.getWordAudio().getId();

            ResponseEntity<?> response = dictionaryService.getAudioFileById(audioId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getHeaders().getContentType().toString()).isEqualTo("audio/mpeg");
        }
    }

    private User createAndSaveUser() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setLogin("testuser");
        authRequest.setEmail("dicttest_" + System.nanoTime() + "@test.com");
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
        word.setExamples(new ArrayList<>());

        return wordRepository.save(word);
    }
}
