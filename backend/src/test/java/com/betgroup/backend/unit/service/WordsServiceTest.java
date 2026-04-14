package com.betgroup.backend.unit.service;

import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.WordState;
import com.betgroup.backend.dtos.WordStateChange;
import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link WordsService}.
 * Проверяют поиск слов, смену статуса, добавление перевода и вспомогательные операции.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WordsService: юнит-тесты")
class WordsServiceTest {

    @Mock
    private YandexApiService yandexApiService;

    @Mock
    private AuthValidationService validationService;

    @Mock
    private WordAudioService wordAudioService;

    @Mock
    private WordRepository wordRepository;

    @Mock
    private UserDictionaryStatsService userDictionaryStatsService;

    @Mock
    private LocaleService localeService;

    @InjectMocks
    private WordsService wordsService;

    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en");
    }

    @Nested
    @DisplayName("getWord")
    class GetWord {

        /**
         * Проверяет делегирование поиска слова в репозиторий.
         */
        @Test
        @DisplayName("слово найдено — возвращает Optional с Word")
        void getWordFound() {
            Word word = createWord("cat", WordStatus.NEW);
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

            Optional<Word> result = wordsService.findByStudyLangWord(1L, "cat", "en", "ru");

            assertThat(result).isPresent();
            assertThat(result.get().getStudyLangWord()).isEqualTo("cat");
        }

        /**
         * Проверяет возврат пустого Optional, если слово не найдено.
         */
        @Test
        @DisplayName("слово не найдено — возвращает пустой Optional")
        void getWordNotFound() {
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());

            Optional<Word> result = wordsService.findByStudyLangWord(1L, "xyz", "en", "ru");

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getWordsSearch")
    class GetWordsSearch {

        /**
         * Проверяет поиск английского слова — перевод на язык пользователя.
         */
        @Test
        @DisplayName("запрос на английском — переводит на язык пользователя")
        void getWordsSearchEnglishQuery() {
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(yandexApiService.translate("cat", "en", "ru")).thenReturn("кот");
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.empty());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "cat");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("cat");
            assertThat(suggestion.getTranslation()).isEqualTo("кот");
            assertThat(suggestion.getState()).isEqualTo(WordState.NEW);
        }

        /**
         * Проверяет поиск слова на другом языке — переводит на английский.
         */
        @Test
        @DisplayName("запрос не на английском — переводит на английский")
        void getWordsSearchNonEnglishQuery() {
            when(yandexApiService.detectLanguage("кот")).thenReturn("ru");
            when(yandexApiService.translate("кот", "ru", "en")).thenReturn("cat");
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.empty());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "кот");

            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("cat");
            assertThat(suggestion.getTranslation()).isEqualTo("кот");
        }

        /**
         * Проверяет, что для уже добавленного слова возвращается его текущий статус.
         */
        @Test
        @DisplayName("слово уже в словаре — возвращает текущий статус LEARNING")
        void getWordsSearchExistingWordReturnsCurrentState() {
            Word existingWord = createWord("cat", WordStatus.LEARNING);
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(yandexApiService.translate("cat", "en", "ru")).thenReturn("кот");
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(existingWord));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "cat");

            assertThat(response.getBody().getListWords().getFirst().getState()).isEqualTo(WordState.LEARNING);
        }
    }

    @Nested
    @DisplayName("changeWordStatus")
    class ChangeWordStatus {

        /**
         * Проверяет обновление статуса для уже существующего слова.
         */
        @Test
        @DisplayName("слово существует — обновляет статус на NEW")
        void changeWordStatusExistingWord() {
            Word word = createWord("cat", WordStatus.LEARNED);
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);

            ResponseEntity<OkApiResponse> response = wordsService.changeWordStatus(userDetails, "cat", stateChange);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(word.getStatus()).isEqualTo(WordStatus.NEW);
            verify(wordRepository).save(word);
        }

        /**
         * Проверяет создание нового слова с переводом из запроса.
         */
        @Test
        @DisplayName("слово не существует, перевод в запросе — создаёт новое слово с указанным переводом")
        void changeWordStatusNewWordWithProvidedTranslation() {
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.empty());
            when(localeService.hasBackendTts("en")).thenReturn(true);

            WordAudio audio = new WordAudio();
            audio.setId(10L);
            when(wordAudioService.getAudio("cat", "en")).thenReturn(audio);

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);
            stateChange.setTranslation("кот");

            ResponseEntity<OkApiResponse> response = wordsService.changeWordStatus(userDetails, "cat", stateChange);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            verify(wordRepository).save(argThat(w ->
                    w.getUserLangWord().equals("кот") &&
                    w.getStudyLangWord().equals("cat") &&
                    w.getStatus() == WordStatus.NEW
            ));
            verify(userDictionaryStatsService).addNewWord(1L);
        }

        /**
         * Проверяет создание нового слова с автоматическим переводом через Yandex API.
         */
        @Test
        @DisplayName("слово не существует, перевод отсутствует — переводит через Yandex API")
        void changeWordStatusNewWordAutoTranslation() {
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.empty());
            when(yandexApiService.translate("cat", "en", "ru")).thenReturn("кот");
            when(localeService.hasBackendTts("en")).thenReturn(true);

            WordAudio audio = new WordAudio();
            audio.setId(10L);
            when(wordAudioService.getAudio("cat", "en")).thenReturn(audio);

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);
            stateChange.setTranslation(null);

            wordsService.changeWordStatus(userDetails, "cat", stateChange);

            verify(yandexApiService).translate("cat", "en", "ru");
            verify(wordRepository).save(argThat(w -> w.getUserLangWord().equals("кот")));
        }

        /**
         * Проверяет, что для неподдерживаемого языка выбрасывается исключение.
         */
        @Test
        @DisplayName("язык не английский — выбрасывает UnsupportedLanguageException")
        void changeWordStatusUnsupportedLanguage() {
            when(yandexApiService.detectLanguage("кот")).thenReturn("ru");

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);

            assertThatThrownBy(() -> wordsService.changeWordStatus(userDetails, "кот", stateChange))
                    .isInstanceOf(UnsupportedLanguageException.class);
        }

        /**
         * Проверяет маппинг статусов LEARNING и LEARNED.
         */
        @Test
        @DisplayName("статус LEARNED — маппится в WordStatus.LEARNED")
        void changeWordStatusLearnedMapping() {
            Word word = createWord("cat", WordStatus.NEW);
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.LEARNED);

            wordsService.changeWordStatus(userDetails, "cat", stateChange);

            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNED);
        }
    }

    @Nested
    @DisplayName("addTranslation")
    class AddTranslation {

        /**
         * Проверяет успешное добавление перевода к слову.
         */
        @Test
        @DisplayName("слово найдено, валидные данные — обновляет перевод")
        void addTranslationSuccess() {
            Word word = createWord("cat", WordStatus.NEW);
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

            ResponseEntity<OkApiResponse> response = wordsService.addTranslation(userDetails, "cat", "котик");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(word.getUserLangWord()).isEqualTo("котик");
            verify(wordRepository).save(word);
        }

        /**
         * Проверяет, что пустой запрос вызывает ResponseStatusException.
         */
        @Test
        @DisplayName("пустой query — выбрасывает ResponseStatusException BAD_REQUEST")
        void addTranslationEmptyQuery() {
            assertThatThrownBy(() -> wordsService.addTranslation(userDetails, "", "test"))
                    .isInstanceOf(ResponseStatusException.class)
                    .hasMessageContaining("Query must not be empty");
        }

        /**
         * Проверяет, что null query вызывает ResponseStatusException.
         */
        @Test
        @DisplayName("null query — выбрасывает ResponseStatusException BAD_REQUEST")
        void addTranslationNullQuery() {
            assertThatThrownBy(() -> wordsService.addTranslation(userDetails, null, "test"))
                    .isInstanceOf(ResponseStatusException.class);
        }

        /**
         * Проверяет, что пустой перевод вызывает ResponseStatusException.
         */
        @Test
        @DisplayName("пустой перевод — выбрасывает ResponseStatusException BAD_REQUEST")
        void addTranslationEmptyTranslation() {
            assertThatThrownBy(() -> wordsService.addTranslation(userDetails, "cat", ""))
                    .isInstanceOf(ResponseStatusException.class)
                    .hasMessageContaining("Translation must not be empty");
        }

        /**
         * Проверяет, что для несуществующего слова выбрасывается WordNotFoundException.
         */
        @Test
        @DisplayName("слово не найдено — выбрасывает WordNotFoundException")
        void addTranslationWordNotFound() {
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> wordsService.addTranslation(userDetails, "xyz", "test"))
                    .isInstanceOf(WordNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("save и вспомогательные методы")
    class HelperMethods {

        /**
         * Проверяет делегирование save в репозиторий.
         */
        @Test
        @DisplayName("save — делегирует вызов в wordRepository.save")
        void saveDelegates() {
            Word word = createWord("cat", WordStatus.NEW);
            wordsService.save(word);
            verify(wordRepository).save(word);
        }

        /**
         * Проверяет поиск по переводу на язык пользователя.
         */
        @Test
        @DisplayName("findByUserLangWord — делегирует поиск по переводу")
        void findByUserLangWordDelegates() {
            when(wordRepository.findByUserIdAndUserLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "кот", "en", "ru")).thenReturn(Optional.empty());

            Optional<Word> result = wordsService.findByUserLangWord(1L, "кот", "en", "ru");

            assertThat(result).isEmpty();
            verify(wordRepository).findByUserIdAndUserLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "кот", "en", "ru");
        }

        /**
         * Проверяет удаление всех слов пользователя.
         */
        @Test
        @DisplayName("deleteAll — делегирует удаление в репозиторий")
        void deleteAllDelegates() {
            wordsService.deleteAll(1L);
            verify(wordRepository).deleteAllById(1L);
        }
    }

    private Word createWord(String studyLangWord, WordStatus status) {
        Word word = new Word();
        word.setId(1L);
        word.setUserId(1L);
        word.setStudyLangWord(studyLangWord);
        word.setUserLangWord("перевод");
        word.setStatus(status);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());

        WordAudio audio = new WordAudio();
        audio.setId(10L);
        word.setWordAudio(audio);

        return word;
    }
}
