package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.exception_handling.WordExampleNotFoundException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.WordExampleRepository;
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
    private AudioRepository audioRepository;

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
        userDetails = new CustomUserDetails(testUser.getId(), testUser.getEmail(), testUser.getPassword(), "ru", "en", Role.USER);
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

            DictionaryListResponse response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getDictionary()).hasSize(2);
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

            DictionaryListResponse response = dictionaryService.getDictionary(0, 10, "learned", userDetails);

            assertThat(response.getDictionary()).hasSize(1);
            assertThat(response.getDictionary().getFirst().getLangTo()).isEqualTo("dog");
        }

        /**
         * Проверяет, что пустой словарь возвращает пустой список.
         */
        @Test
        @DisplayName("пустой словарь — возвращает пустой список")
        @Transactional
        void getDictionaryEmptyDictionary() {
            DictionaryListResponse response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getDictionary()).isEmpty();
            assertThat(response.getTotal()).isZero();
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

            DictionaryListResponse response = dictionaryService.getDictionary(1, 1, "all", userDetails);

            assertThat(response.getDictionary()).hasSize(1);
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

            DictionaryListResponse response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getDictionary())
                    .extracting(DictionaryListResponse.DictionaryEntry::getWordId)
                    .containsExactlyInAnyOrder(cat.getId(), dog.getId());
        }
    }

    @Nested
    @DisplayName("getWordExamples")
    class GetWordExamples {

        /**
         * Проверяет получение примеров слова по wordId из реальной БД.
         */
        @Test
        @DisplayName("слово с примерами — возвращает все примеры по wordId")
        @Transactional
        void getWordExamplesByWordIdReturnsExamples() {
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

            ResponseEntity<WordExamplesDto> response = dictionaryService.getWordExamples(userDetails, word.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getExamples()).hasSize(2);
        }

        /**
         * Проверяет, что запрос примеров по несуществующему wordId бросает WordNotFoundException.
         */
        @Test
        @DisplayName("несуществующий wordId — выбрасывает WordNotFoundException")
        @Transactional
        void getWordExamplesNotFoundThrows() {
            assertThatThrownBy(() -> dictionaryService.getWordExamples(userDetails, 999999L))
                    .isInstanceOf(WordNotFoundException.class);
        }

        /**
         * Проверяет контроль доступа: чужой wordId — WordNotFoundException.
         */
        @Test
        @DisplayName("wordId чужого пользователя — выбрасывает WordNotFoundException")
        @Transactional
        void getWordExamplesWrongUserIdThrows() {
            User otherUser = createAndSaveUser();
            CustomUserDetails otherDetails = new CustomUserDetails(
                    otherUser.getId(), otherUser.getEmail(), otherUser.getPassword(), "ru", "en", Role.USER);

            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            assertThatThrownBy(() -> dictionaryService.getWordExamples(otherDetails, word.getId()))
                    .isInstanceOf(WordNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteWord")
    class DeleteWord {

        /**
         * Проверяет удаление слова по wordId из реальной БД.
         */
        @Test
        @DisplayName("существующий wordId — удаляет из БД и возвращает success")
        @Transactional
        void deleteWordByWordIdRemovesFromDb() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);
            Locale locale = Locale.forLanguageTag("ru");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, word.getId(), locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();
            assertThat(wordRepository.findById(word.getId())).isEmpty();
        }

        /**
         * Проверяет ответ при попытке удалить несуществующий wordId.
         */
        @Test
        @DisplayName("несуществующий wordId — возвращает bad request")
        @Transactional
        void deleteWordNotFoundReturnsBadRequest() {
            Locale locale = Locale.forLanguageTag("ru");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, 999999L, locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().isSuccess()).isFalse();
        }

        /**
         * Проверяет контроль доступа: чужой wordId — bad request и слово не удаляется.
         */
        @Test
        @DisplayName("wordId чужого пользователя — bad request, слово остаётся в БД")
        @Transactional
        void deleteWordForeignUserReturnsBadRequest() {
            User otherUser = createAndSaveUser();
            CustomUserDetails otherDetails = new CustomUserDetails(
                    otherUser.getId(), otherUser.getEmail(), otherUser.getPassword(), "ru", "en", Role.USER);

            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);
            Locale locale = Locale.forLanguageTag("ru");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(otherDetails, word.getId(), locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(wordRepository.findById(word.getId())).isPresent();
        }
    }

    @Nested
    @DisplayName("addWordExample")
    class AddWordExample {

        /**
         * Проверяет сохранение нового примера по wordId в реальную БД.
         */
        @Test
        @DisplayName("добавление примера по wordId — сохраняется в БД с id")
        @Transactional
        void addWordExampleByWordIdPersistsInDb() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setText("The cat is here.");

            ResponseEntity<WordExamplesDto.Example> response = dictionaryService.addWordExample(userDetails, word.getId(), exampleDto);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getId()).isNotNull();
            assertThat(response.getBody().getText()).isEqualTo("The cat is here.");

            Long exampleId = Long.valueOf(response.getBody().getId());
            assertThat(wordExampleRepository.findById(exampleId)).isPresent();
        }
    }

    @Nested
    @DisplayName("deleteWordExample")
    class DeleteWordExample {

        /**
         * Подтверждает, что cascade на Word.examples не сносит само слово и братьев
         * удаляемого примера — удалится только один указанный пример.
         */
        @Test
        @DisplayName("удаление одного примера не задевает слово и другие примеры")
        @Transactional
        void deletesExampleWithoutAffectingWord() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            WordExample first = new WordExample();
            first.setSentence("The cat sleeps.");
            first.setWord(word);
            first = wordExampleRepository.save(first);

            WordExample second = new WordExample();
            second.setSentence("The cat runs.");
            second.setWord(word);
            second = wordExampleRepository.save(second);

            Locale locale = Locale.forLanguageTag("ru");
            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWordExample(
                    userDetails, word.getId(), first.getId(), locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();
            assertThat(wordExampleRepository.findById(first.getId())).isEmpty();
            assertThat(wordExampleRepository.findById(second.getId())).isPresent();
            assertThat(wordRepository.findById(word.getId())).isPresent();
        }

        /**
         * Повторный delete на уже удалённый id должен дать 404 через WordExampleNotFoundException —
         * не 500 от каких-нибудь stale-ссылок Hibernate.
         */
        @Test
        @DisplayName("повторный delete на удалённый exampleId — WordExampleNotFoundException")
        @Transactional
        void deleteIsIdempotent() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            WordExample example = new WordExample();
            example.setSentence("The cat sleeps.");
            example.setWord(word);
            example = wordExampleRepository.save(example);
            Long exampleId = example.getId();

            Locale locale = Locale.forLanguageTag("ru");
            dictionaryService.deleteWordExample(userDetails, word.getId(), exampleId, locale);

            assertThatThrownBy(() -> dictionaryService.deleteWordExample(
                    userDetails, word.getId(), exampleId, locale))
                    .isInstanceOf(WordExampleNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("changeTranslation")
    class ChangeTranslation {

        /**
         * Проверяет обновление перевода слова по wordId в реальной БД.
         */
        @Test
        @DisplayName("изменение перевода по wordId — обновляется в БД")
        @Transactional
        void changeTranslationByWordIdUpdatesInDb() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            AddTranslationRequest request = new AddTranslationRequest();
            request.setTranslation("котик");

            ResponseEntity<ChangeTranslationResponse> response = dictionaryService.changeTranslation(userDetails, word.getId(), request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();

            Word updated = wordRepository.findById(word.getId()).orElseThrow();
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

    @Nested
    @DisplayName("getAudio")
    class GetAudio {

        /**
         * Проверяет получение аудио по wordId из реальной БД.
         */
        @Test
        @DisplayName("wordId с аудио — возвращает WordAudioDto")
        @Transactional
        void getAudioByWordIdReturnsDto() {
            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            ResponseEntity<?> response = dictionaryService.getAudio(userDetails, word.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            WordAudioDto body = (WordAudioDto) response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getAudioData()).isNotEmpty();
        }

        /**
         * Проверяет, что для слова без аудио (не-TTS язык) возвращается 204 No Content.
         */
        @Test
        @DisplayName("wordId без аудио (не-TTS) — 204 No Content")
        @Transactional
        void getAudioByWordIdNonTtsReturns204() {
            Word word = createAndSaveWordWithoutAudio("gato", "кот", WordStatus.NEW, "es");

            CustomUserDetails esUserDetails = new CustomUserDetails(
                    testUser.getId(), testUser.getEmail(), testUser.getPassword(), "ru", "es", Role.USER);

            ResponseEntity<?> response = dictionaryService.getAudio(esUserDetails, word.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        }

        /**
         * Проверяет, что для несуществующего wordId — WordNotFoundException.
         */
        @Test
        @DisplayName("несуществующий wordId — WordNotFoundException")
        @Transactional
        void getAudioByWordIdNotFoundThrows() {
            assertThatThrownBy(() -> dictionaryService.getAudio(userDetails, 999999L))
                    .isInstanceOf(WordNotFoundException.class);
        }

        /**
         * Проверяет контроль доступа: чужой wordId — WordNotFoundException.
         */
        @Test
        @DisplayName("wordId чужого пользователя — WordNotFoundException")
        @Transactional
        void getAudioByWordIdForeignUserThrows() {
            User otherUser = createAndSaveUser();
            CustomUserDetails otherDetails = new CustomUserDetails(
                    otherUser.getId(), otherUser.getEmail(), otherUser.getPassword(), "ru", "en", Role.USER);

            Word word = createAndSaveWord("cat", "кот", WordStatus.NEW);

            assertThatThrownBy(() -> dictionaryService.getAudio(otherDetails, word.getId()))
                    .isInstanceOf(WordNotFoundException.class);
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
        word.setExamples(new ArrayList<>());

        return wordRepository.save(word);
    }

    private Word createAndSaveWordWithoutAudio(String studyLangWord, String userLangWord, WordStatus status, String studyLanguage) {
        Word word = new Word();
        word.setUserId(testUser.getId());
        word.setStudyLangWord(studyLangWord);
        word.setUserLangWord(userLangWord);
        word.setStudyLanguage(studyLanguage);
        word.setNativeLanguage("ru");
        word.setStatus(status);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());
        word.setWordAudio(null);
        word.setExamples(new ArrayList<>());

        return wordRepository.save(word);
    }
}
