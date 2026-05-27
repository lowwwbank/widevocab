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
import java.util.Collections;
import java.util.List;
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
    private YandexDictionaryService yandexDictionaryService;

    @Mock
    private YandexSpellerService yandexSpellerService;

    @Mock
    private AuthValidationService validationService;

    @Mock
    private WordAudioService wordAudioService;

    @Mock
    private WordRepository wordRepository;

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
         * Dictionary пустой и в словаре нет ничего — fallback на translate, один suggestion NEW.
         */
        @Test
        @DisplayName("Dictionary пустой, savedPairs пустой, query на study — fallback на translate")
        void dictionaryEmptyAndNoSavedPairsFallbackToTranslate() {
            when(yandexApiService.detectLanguage("cat")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "cat", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexDictionaryService.lookupTranslations("cat", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexApiService.translate("cat", "en", "ru")).thenReturn("кот");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "cat");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getListWords()).hasSize(1);
            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("cat");
            assertThat(suggestion.getTranslation()).isEqualTo("кот");
            assertThat(suggestion.getState()).isEqualTo(WordState.NEW);
            assertThat(suggestion.getId()).isNull();
        }

        /**
         * Query на native, Dictionary и словарь пусты — fallback переводит query через Yandex Translate
         * на изучаемый язык. Перевод в обратную сторону не делается.
         */
        @Test
        @DisplayName("Dictionary пустой, savedPairs пустой, query на native — fallback переводит на study")
        void dictionaryEmptyAndNoSavedPairsNativeQueryFallback() {
            when(yandexApiService.detectLanguage("кот")).thenReturn("ru");
            when(wordRepository.findAllByTranslation(1L, "кот", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexDictionaryService.lookupTranslations("кот", "ru", "en"))
                    .thenReturn(Collections.emptyList());
            when(yandexApiService.translate("кот", "ru", "en")).thenReturn("cat");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "кот");

            assertThat(response.getBody().getListWords()).hasSize(1);
            WordsSearchResponse.WordSuggestion suggestion = response.getBody().getListWords().getFirst();
            assertThat(suggestion.getWord()).isEqualTo("cat");
            assertThat(suggestion.getTranslation()).isEqualTo("кот");
            verify(yandexApiService, never()).translate("cat", "en", "ru");
        }

        /**
         * Dictionary даёт несколько вариантов, словарь пуст — все варианты как NEW.
         */
        @Test
        @DisplayName("Dictionary вернул несколько вариантов — все как NEW")
        void dictionaryReturnsMultipleVariantsNoSavedPairs() {
            when(yandexApiService.detectLanguage("fire")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "fire", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexDictionaryService.lookupTranslations("fire", "en", "ru"))
                    .thenReturn(List.of("огонь", "стрелять"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "fire");

            List<WordsSearchResponse.WordSuggestion> suggestions = response.getBody().getListWords();
            assertThat(suggestions).hasSize(2);
            assertThat(suggestions).extracting(WordsSearchResponse.WordSuggestion::getWord).containsOnly("fire");
            assertThat(suggestions).extracting(WordsSearchResponse.WordSuggestion::getTranslation)
                    .containsExactly("огонь", "стрелять");
            assertThat(suggestions).extracting(WordsSearchResponse.WordSuggestion::getState).containsOnly(WordState.NEW);
            verify(yandexApiService, never()).translate(anyString(), anyString(), anyString());
        }

        /**
         * Query на study, в словаре есть две сохранённые пары — обе возвращаются с id и статусом.
         */
        @Test
        @DisplayName("query на study, savedPairs есть — возвращает их с id и статусом перед вариантами Dictionary")
        void studyQueryReturnsSavedPairsWithStateBeforeDictionaryVariants() {
            Word saved1 = createWord("fire", WordStatus.LEARNING);
            saved1.setId(42L);
            saved1.setUserLangWord("огонь");
            Word saved2 = createWord("fire", WordStatus.NEW);
            saved2.setId(43L);
            saved2.setUserLangWord("стрелять");

            when(yandexApiService.detectLanguage("fire")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "fire", "en", "ru"))
                    .thenReturn(List.of(saved1, saved2));
            when(yandexDictionaryService.lookupTranslations("fire", "en", "ru"))
                    .thenReturn(List.of("огонь", "стрелять", "пламя"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "fire");

            List<WordsSearchResponse.WordSuggestion> suggestions = response.getBody().getListWords();
            assertThat(suggestions).hasSize(3);
            assertThat(suggestions.get(0).getTranslation()).isEqualTo("огонь");
            assertThat(suggestions.get(0).getId()).isEqualTo(42L);
            assertThat(suggestions.get(0).getState()).isEqualTo(WordState.LEARNING);
            assertThat(suggestions.get(1).getTranslation()).isEqualTo("стрелять");
            assertThat(suggestions.get(1).getId()).isEqualTo(43L);
            assertThat(suggestions.get(1).getState()).isEqualTo(WordState.STUDY);
            assertThat(suggestions.get(2).getTranslation()).isEqualTo("пламя");
            assertThat(suggestions.get(2).getId()).isNull();
            assertThat(suggestions.get(2).getState()).isEqualTo(WordState.NEW);
        }

        /**
         * Query на native, Dictionary даёт варианты на study, в словаре есть две пары с этим переводом.
         * Сохранённые пары идут первыми; Dictionary-варианты, дублирующие сохранённые, отбрасываются;
         * остальные добавляются как NEW (translation = query).
         */
        @Test
        @DisplayName("query на native — savedPairs первыми, новые Dictionary-варианты с translation=query")
        void nativeQueryReturnsSavedPairsAndNewDictionaryVariants() {
            Word fire = createWord("fire", WordStatus.LEARNED);
            fire.setId(50L);
            fire.setUserLangWord("огонь");
            Word blaze = createWord("blaze", WordStatus.NEW);
            blaze.setId(51L);
            blaze.setUserLangWord("огонь");

            when(yandexApiService.detectLanguage("огонь")).thenReturn("ru");
            when(wordRepository.findAllByTranslation(1L, "огонь", "en", "ru"))
                    .thenReturn(List.of(fire, blaze));
            when(yandexDictionaryService.lookupTranslations("огонь", "ru", "en"))
                    .thenReturn(List.of("fire", "blaze", "flame"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "огонь");

            List<WordsSearchResponse.WordSuggestion> suggestions = response.getBody().getListWords();
            assertThat(suggestions).hasSize(3);
            assertThat(suggestions.get(0).getWord()).isEqualTo("fire");
            assertThat(suggestions.get(0).getTranslation()).isEqualTo("огонь");
            assertThat(suggestions.get(0).getId()).isEqualTo(50L);
            assertThat(suggestions.get(0).getState()).isEqualTo(WordState.LEARNED);
            assertThat(suggestions.get(1).getWord()).isEqualTo("blaze");
            assertThat(suggestions.get(1).getTranslation()).isEqualTo("огонь");
            assertThat(suggestions.get(1).getId()).isEqualTo(51L);
            assertThat(suggestions.get(2).getWord()).isEqualTo("flame");
            assertThat(suggestions.get(2).getTranslation()).isEqualTo("огонь");
            assertThat(suggestions.get(2).getId()).isNull();
            assertThat(suggestions.get(2).getState()).isEqualTo(WordState.NEW);
            verify(yandexApiService, never()).translate(anyString(), anyString(), anyString());
        }

        /**
         * SavedPairs не пусто, Dictionary тоже пуст — fallback не срабатывает, возвращаются только saved.
         */
        @Test
        @DisplayName("savedPairs есть, Dictionary пустой — fallback на translate не вызывается")
        void savedPairsExistDictionaryEmptyDoesNotFallback() {
            Word saved = createWord("fire", WordStatus.LEARNING);
            saved.setId(42L);
            saved.setUserLangWord("огонь");

            when(yandexApiService.detectLanguage("fire")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "fire", "en", "ru"))
                    .thenReturn(List.of(saved));
            when(yandexDictionaryService.lookupTranslations("fire", "en", "ru"))
                    .thenReturn(Collections.emptyList());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "fire");

            List<WordsSearchResponse.WordSuggestion> suggestions = response.getBody().getListWords();
            assertThat(suggestions).hasSize(1);
            assertThat(suggestions.getFirst().getId()).isEqualTo(42L);
            verify(yandexApiService, never()).translate(anyString(), anyString(), anyString());
        }

        /**
         * Дубликат пары между savedPairs и Dictionary — учитывается case-insensitive.
         */
        @Test
        @DisplayName("дубликат с savedPair — Dictionary-вариант с тем же переводом отбрасывается")
        void dictionaryVariantDuplicatingSavedPairIsSkipped() {
            Word saved = createWord("Fire", WordStatus.LEARNING);
            saved.setId(99L);
            saved.setUserLangWord("Огонь");

            when(yandexApiService.detectLanguage("fire")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "fire", "en", "ru"))
                    .thenReturn(List.of(saved));
            when(yandexDictionaryService.lookupTranslations("fire", "en", "ru"))
                    .thenReturn(List.of("огонь", "стрелять"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "fire");

            List<WordsSearchResponse.WordSuggestion> suggestions = response.getBody().getListWords();
            assertThat(suggestions).hasSize(2);
            assertThat(suggestions.get(0).getTranslation()).isEqualTo("Огонь");
            assertThat(suggestions.get(0).getId()).isEqualTo(99L);
            assertThat(suggestions.get(1).getTranslation()).isEqualTo("стрелять");
            assertThat(suggestions.get(1).getId()).isNull();
        }
    }

    @Nested
    @DisplayName("getWordsSearch — Speller correctedQuery")
    class GetWordsSearchSpeller {

        /**
         * Query на study с опечаткой, fallback на Translate сработал — correctedQuery подтягивается из Speller.
         * Translate возвращает перевод для ИСХОДНОГО query, как пользователь ввёл.
         */
        @Test
        @DisplayName("studyLang query с опечаткой — listWords=translate(query), correctedQuery=исправление")
        void studyQueryWithTypoExposesCorrectedQueryAndKeepsOriginalTranslation() {
            when(yandexApiService.detectLanguage("recieve")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "recieve", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexDictionaryService.lookupTranslations("recieve", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexApiService.translate("recieve", "en", "ru")).thenReturn("получать");
            when(yandexSpellerService.getCorrectedText("recieve", "en"))
                    .thenReturn(Optional.of("receive"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "recieve");

            assertThat(response.getBody().getListWords()).hasSize(1);
            assertThat(response.getBody().getListWords().getFirst().getWord()).isEqualTo("recieve");
            assertThat(response.getBody().getListWords().getFirst().getTranslation()).isEqualTo("получать");
            assertThat(response.getBody().getCorrectedQuery()).isEqualTo("receive");
        }

        /**
         * Query на native (ru) с опечаткой — correctedQuery подтягивается, Translate уходит на ИСХОДНЫЙ query.
         */
        @Test
        @DisplayName("nativeLang query с опечаткой (ru) — correctedQuery установлен")
        void nativeQueryWithTypoExposesCorrectedQuery() {
            when(yandexApiService.detectLanguage("сабака")).thenReturn("ru");
            when(wordRepository.findAllByTranslation(1L, "сабака", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexDictionaryService.lookupTranslations("сабака", "ru", "en"))
                    .thenReturn(Collections.emptyList());
            when(yandexApiService.translate("сабака", "ru", "en")).thenReturn("sabaka");
            when(yandexSpellerService.getCorrectedText("сабака", "ru"))
                    .thenReturn(Optional.of("собака"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "сабака");

            assertThat(response.getBody().getCorrectedQuery()).isEqualTo("собака");
        }

        /**
         * Speller вернул empty — correctedQuery остаётся null, поведение fallback не меняется.
         */
        @Test
        @DisplayName("fallback ветка, Speller не нашёл ошибок — correctedQuery=null")
        void fallbackWithoutSpellerCorrectionLeavesCorrectedQueryNull() {
            when(yandexApiService.detectLanguage("xenongun")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "xenongun", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexDictionaryService.lookupTranslations("xenongun", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexApiService.translate("xenongun", "en", "ru")).thenReturn("ксенон");
            when(yandexSpellerService.getCorrectedText("xenongun", "en"))
                    .thenReturn(Optional.empty());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "xenongun");

            assertThat(response.getBody().getCorrectedQuery()).isNull();
            assertThat(response.getBody().getListWords()).hasSize(1);
        }

        /**
         * Dictionary вернул варианты — fallback не срабатывает, Speller тоже не дёргается.
         */
        @Test
        @DisplayName("Dictionary вернул результаты — Speller не вызывается")
        void doesNotCallSpellerWhenDictionaryHasResults() {
            when(yandexApiService.detectLanguage("fire")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "fire", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexDictionaryService.lookupTranslations("fire", "en", "ru"))
                    .thenReturn(List.of("огонь"));

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "fire");

            assertThat(response.getBody().getCorrectedQuery()).isNull();
            verify(yandexSpellerService, never()).getCorrectedText(anyString(), anyString());
        }

        /**
         * savedPairs не пуст — fallback не срабатывает, Speller не дёргается.
         */
        @Test
        @DisplayName("savedPairs есть — Speller не вызывается")
        void doesNotCallSpellerWhenSavedPairsExist() {
            Word saved = createWord("fire", WordStatus.LEARNING);
            saved.setId(42L);
            saved.setUserLangWord("огонь");

            when(yandexApiService.detectLanguage("fire")).thenReturn("en");
            when(wordRepository.findAllStudyWords(1L, "fire", "en", "ru"))
                    .thenReturn(List.of(saved));
            when(yandexDictionaryService.lookupTranslations("fire", "en", "ru"))
                    .thenReturn(Collections.emptyList());

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "fire");

            assertThat(response.getBody().getCorrectedQuery()).isNull();
            verify(yandexSpellerService, never()).getCorrectedText(anyString(), anyString());
        }

        /**
         * Третий язык (detected ≠ studyLang ≠ nativeLang) — Speller не дёргается даже на fallback.
         * Подсказка для случайного третьего языка не имеет смысла для пользователя.
         */
        @Test
        @DisplayName("третий язык запроса — Speller не вызывается")
        void doesNotCallSpellerForThirdLanguageBranch() {
            when(yandexApiService.detectLanguage("Haus")).thenReturn("de");
            when(yandexApiService.translate("Haus", "de", "en")).thenReturn("house");
            when(yandexDictionaryService.lookupTranslations("house", "en", "ru"))
                    .thenReturn(Collections.emptyList());
            when(yandexApiService.translate("house", "en", "ru")).thenReturn("дом");

            ResponseEntity<WordsSearchResponse> response = wordsService.getWordsSearch(userDetails, "Haus");

            assertThat(response.getBody().getCorrectedQuery()).isNull();
            verify(yandexSpellerService, never()).getCorrectedText(anyString(), anyString());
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
