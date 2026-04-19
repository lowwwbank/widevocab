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
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.entities.Role;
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

    @Mock
    private AudioRepository audioRepository;

    @InjectMocks
    private WordsService wordsService;

    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("getWordsSearch")
    class GetWordsSearch {

        /**
         * Проверяет поиск слова, которого нет в словаре — возвращает NEW без id.
         */
        @Test
        @DisplayName("пара не в словаре — возвращает NEW без id")
        void getWordsSearchNewWord() {
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(yandexApiService.translate("cat", "en", "ru")).thenReturn("кот");
            when(wordRepository.findExactMatch(1L, "cat", "кот", "en", "ru"))
                    .thenReturn(Optional.empty());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "cat");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("cat");
            assertThat(suggestion.getTranslation()).isEqualTo("кот");
            assertThat(suggestion.getState()).isEqualTo(WordState.NEW);
            assertThat(suggestion.getId()).isNull();
        }

        /**
         * Проверяет поиск слова на нативном языке — переводит на изучаемый.
         */
        @Test
        @DisplayName("запрос на нативном языке — переводит на изучаемый")
        void getWordsSearchNativeLanguageQuery() {
            when(yandexApiService.detectLanguage("кот")).thenReturn("ru");
            when(yandexApiService.translate("кот", "ru", "en")).thenReturn("cat");
            when(wordRepository.findExactMatch(1L, "cat", "кот", "en", "ru"))
                    .thenReturn(Optional.empty());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "кот");

            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("cat");
            assertThat(suggestion.getTranslation()).isEqualTo("кот");
        }

        /**
         * Проверяет, что для существующей пары возвращается текущий статус и id.
         */
        @Test
        @DisplayName("пара уже в словаре — возвращает текущий статус и id")
        void getWordsSearchExistingPairReturnsCurrentState() {
            Word existingWord = createWord("cat", WordStatus.LEARNING);
            existingWord.setId(42L);
            existingWord.setUserLangWord("кот");
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(yandexApiService.translate("cat", "en", "ru")).thenReturn("кот");
            when(wordRepository.findExactMatch(1L, "cat", "кот", "en", "ru"))
                    .thenReturn(Optional.of(existingWord));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "cat");

            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getState()).isEqualTo(WordState.LEARNING);
            assertThat(suggestion.getId()).isEqualTo(42L);
        }

        /**
         * Проверяет, что при наличии слова с другим переводом возвращается NEW.
         */
        @Test
        @DisplayName("слово в словаре с другим переводом — возвращает NEW")
        void getWordsSearchDifferentTranslationReturnsNew() {
            when(yandexApiService.detectLanguage("привет")).thenReturn("ru");
            when(yandexApiService.translate("привет", "ru", "en")).thenReturn("hello");
            when(wordRepository.findExactMatch(1L, "hello", "привет", "en", "ru"))
                    .thenReturn(Optional.empty());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "привет");

            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("hello");
            assertThat(suggestion.getTranslation()).isEqualTo("привет");
            assertThat(suggestion.getState()).isEqualTo(WordState.NEW);
            assertThat(suggestion.getId()).isNull();
        }
    }

    @Nested
    @DisplayName("changeWordStatus")
    class ChangeWordStatus {

        /**
         * Проверяет обновление статуса при совпадении studyLangWord + userLangWord.
         */
        @Test
        @DisplayName("точное совпадение (studyLangWord + перевод) — обновляет статус существующего слова")
        void changeWordStatusExistingTranslationUpdatesStatus() {
            Word word = createWord("cat", WordStatus.NEW);
            word.setUserLangWord("кот");
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findExactMatch(
                    1L, "cat", "кот", "en", "ru")).thenReturn(Optional.of(word));

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.LEARNED);
            stateChange.setTranslation("кот");

            ResponseEntity<OkApiResponse> response = wordsService.changeWordStatus(userDetails, "cat", stateChange);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNED);
            verify(wordRepository).save(word);
            verify(userDictionaryStatsService, never()).addNewWord(anyLong());
        }

        /**
         * Проверяет создание новой записи при новом переводе уже существующего слова.
         */
        @Test
        @DisplayName("новый перевод существующего слова — создаёт новую запись (INSERT)")
        void changeWordStatusNewTranslationInsertsNewRecord() {
            when(yandexApiService.detectLanguage("cell")).thenReturn("en");
            when(wordRepository.findExactMatch(
                    1L, "cell", "камера", "en", "ru")).thenReturn(Optional.empty());
            when(localeService.hasBackendTts("en")).thenReturn(true);

            WordAudio audio = new WordAudio();
            audio.setId(10L);
            when(wordAudioService.getAudio("cell", "en")).thenReturn(audio);

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);
            stateChange.setTranslation("камера");

            wordsService.changeWordStatus(userDetails, "cell", stateChange);

            verify(wordRepository).save(argThat(w ->
                    w.getStudyLangWord().equals("cell") &&
                    w.getUserLangWord().equals("камера") &&
                    w.getStatus() == WordStatus.NEW
            ));
            verify(userDictionaryStatsService).addNewWord(1L);
        }

        /**
         * Проверяет создание нового слова с переводом из запроса (слово вообще новое).
         */
        @Test
        @DisplayName("слово не существует, перевод в запросе — создаёт новое слово с указанным переводом")
        void changeWordStatusNewWordWithProvidedTranslation() {
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findExactMatch(
                    1L, "cat", "кот", "en", "ru")).thenReturn(Optional.empty());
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
            when(yandexApiService.translate("cat", "en", "ru")).thenReturn("кот");
            when(wordRepository.findExactMatch(
                    1L, "cat", "кот", "en", "ru")).thenReturn(Optional.empty());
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
         * Проверяет, что Yandex вернул существующий перевод → update, а не insert.
         */
        @Test
        @DisplayName("перевод null, Yandex возвращает уже существующий перевод — обновляет статус")
        void changeWordStatusNoTranslationYandexReturnsExisting() {
            Word existing = createWord("cell", WordStatus.NEW);
            existing.setUserLangWord("клетка");

            when(yandexApiService.detectLanguage("cell")).thenReturn("en");
            when(yandexApiService.translate("cell", "en", "ru")).thenReturn("клетка");
            when(wordRepository.findExactMatch(
                    1L, "cell", "клетка", "en", "ru")).thenReturn(Optional.of(existing));

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.LEARNING);

            wordsService.changeWordStatus(userDetails, "cell", stateChange);

            assertThat(existing.getStatus()).isEqualTo(WordStatus.LEARNING);
            verify(wordRepository).save(existing);
            verify(userDictionaryStatsService, never()).addNewWord(anyLong());
        }

        /**
         * Проверяет, что Yandex вернул новый перевод → insert.
         */
        @Test
        @DisplayName("перевод null, Yandex возвращает новый перевод — создаёт новую запись")
        void changeWordStatusNoTranslationYandexReturnsNew() {
            when(yandexApiService.detectLanguage("cell")).thenReturn("en");
            when(yandexApiService.translate("cell", "en", "ru")).thenReturn("камера");
            when(wordRepository.findExactMatch(
                    1L, "cell", "камера", "en", "ru")).thenReturn(Optional.empty());
            when(localeService.hasBackendTts("en")).thenReturn(true);

            WordAudio audio = new WordAudio();
            when(wordAudioService.getAudio("cell", "en")).thenReturn(audio);

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);

            wordsService.changeWordStatus(userDetails, "cell", stateChange);

            verify(wordRepository).save(argThat(w ->
                    w.getUserLangWord().equals("камера") &&
                    w.getStudyLangWord().equals("cell")
            ));
            verify(userDictionaryStatsService).addNewWord(1L);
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
            word.setUserLangWord("кот");
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findExactMatch(
                    1L, "cat", "кот", "en", "ru")).thenReturn(Optional.of(word));

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.LEARNED);
            stateChange.setTranslation("кот");

            wordsService.changeWordStatus(userDetails, "cat", stateChange);

            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNED);
        }

        /**
         * Проверяет создание слова без аудио для не-TTS языка.
         */
        @Test
        @DisplayName("не-TTS язык — создаёт слово с audio=null")
        void changeWordStatusNonTtsLanguageNoAudio() {
            CustomUserDetails esUser = new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "es", Role.USER);
            when(yandexApiService.detectLanguage("gato")).thenReturn("es");
            when(wordRepository.findExactMatch(
                    1L, "gato", "кот", "es", "ru")).thenReturn(Optional.empty());
            when(localeService.hasBackendTts("es")).thenReturn(false);

            WordStateChange stateChange = new WordStateChange();
            stateChange.setState(WordState.STUDY);
            stateChange.setTranslation("кот");

            wordsService.changeWordStatus(esUser, "gato", stateChange);

            verify(wordRepository).save(argThat(w -> w.getWordAudio() == null));
            verify(wordAudioService, never()).getAudio(anyString(), anyString());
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
            when(wordRepository.findStudyWord(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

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
            when(wordRepository.findStudyWord(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());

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
        word.setStudyLanguage("en");
        word.setNativeLanguage("ru");
        word.setStatus(status);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());

        WordAudio audio = new WordAudio();
        audio.setId(10L);
        word.setWordAudio(audio);

        return word;
    }
}
