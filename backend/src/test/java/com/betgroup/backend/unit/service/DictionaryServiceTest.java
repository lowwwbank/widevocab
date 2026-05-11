package com.betgroup.backend.unit.service;

import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.WordExampleNotFoundException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.WordExampleRepository;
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
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link DictionaryService}.
 * Проверяют логику работы со словарём пользователя по wordId: получение списка, удаление слов,
 * управление примерами, изменение перевода и получение аудио.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DictionaryService: юнит-тесты")
class DictionaryServiceTest {

    private static final Long WORD_ID = 42L;
    private static final Long FOREIGN_WORD_ID = 99L;

    @Mock
    private WordRepository wordRepository;

    @Mock
    private WordExampleRepository wordExampleRepository;

    @Mock
    private WordAudioService wordAudioService;

    @Mock
    private MessageSource messageSource;

    @Mock
    private AudioService audioService;

    @Mock
    private YandexApiService yandexApiService;

    @Mock
    private StudySessionService studySessionService;

    @Mock
    private UserDictionaryStatsService userDictionaryStatsService;

    @Mock
    private AudioCleanupService audioCleanupService;

    @InjectMocks
    private DictionaryService dictionaryService;

    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("getDictionary")
    class GetDictionary {

        /**
         * Проверяет получение словаря с фильтром по статусу "learned".
         */
        @Test
        @DisplayName("фильтр learned — возвращает отфильтрованный список")
        void getDictionaryWithLearnedFilter() {
            Word word = createWord(1L, "привет", "hello", WordStatus.LEARNED);

            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("learned"), eq("LEARNED")))
                    .thenReturn(List.of(word));
            when(wordRepository.countByLanguagePairAndStatus(1L, "en", "ru", WordStatus.LEARNED))
                    .thenReturn(1L);

            DictionaryListResponse response = dictionaryService.getDictionary(0, 10, "learned", userDetails);

            assertThat(response).isNotNull();
            assertThat(response.getDictionary()).hasSize(1);
            assertThat(response.getDictionary().getFirst().getLangTo()).isEqualTo("hello");
            assertThat(response.getTotal()).isEqualTo(1);
        }

        /**
         * Проверяет получение словаря без фильтра по статусу.
         */
        @Test
        @DisplayName("без фильтра — sortBy=all, status=null")
        void getDictionaryWithoutFilter() {
            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("all"), isNull()))
                    .thenReturn(List.of());
            when(wordRepository.countByLanguagePair(1L, "en", "ru"))
                    .thenReturn(0L);

            DictionaryListResponse response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getDictionary()).isEmpty();
            assertThat(response.getTotal()).isEqualTo(0);
        }

        /**
         * Проверяет корректный маппинг полей слова в DictionaryEntry.
         */
        @Test
        @DisplayName("маппинг — поля Word корректно отображаются в DictionaryEntry")
        void getDictionaryMapsFieldsCorrectly() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            WordExample example = new WordExample();
            example.setId(7L);
            example.setSentence("The cat is sleeping.");
            example.setTranslation("Кот спит.");
            example.setWord(word);
            word.getExamples().add(example);

            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("new"), eq("NEW")))
                    .thenReturn(List.of(word));
            when(wordRepository.countByLanguagePairAndStatus(1L, "en", "ru", WordStatus.NEW))
                    .thenReturn(1L);

            DictionaryListResponse response = dictionaryService.getDictionary(0, 10, "new", userDetails);

            DictionaryListResponse.DictionaryEntry entry = response.getDictionary().getFirst();
            assertThat(entry.getLangFrom()).isEqualTo("кот");
            assertThat(entry.getLangTo()).isEqualTo("cat");
            assertThat(entry.getStatus()).isEqualTo("new");
            assertThat(entry.getAudioId()).isEqualTo(10L);
            assertThat(entry.getExamples()).hasSize(1);
            assertThat(entry.getExamples().getFirst().getId()).isEqualTo("7");
            assertThat(entry.getExamples().getFirst().getText()).isEqualTo("The cat is sleeping.");
            assertThat(entry.getExamples().getFirst().getTranslation()).isEqualTo("Кот спит.");
        }

        /**
         * Проверяет фильтр по статусу repeat (LEARNING).
         */
        @Test
        @DisplayName("фильтр repeat — передаёт статус LEARNING")
        void getDictionaryWithRepeatFilter() {
            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("repeat"), eq("LEARNING")))
                    .thenReturn(List.of());
            when(wordRepository.countByLanguagePairAndStatus(1L, "en", "ru", WordStatus.LEARNING))
                    .thenReturn(0L);

            dictionaryService.getDictionary(0, 10, "repeat", userDetails);

            verify(wordRepository).findByUserIdWithOffset(1L, "en", "ru", 0, 10, "repeat", "LEARNING");
        }
    }

    @Nested
    @DisplayName("getWordExamples")
    class GetWordExamples {

        /**
         * Проверяет получение примеров для существующего слова по wordId.
         */
        @Test
        @DisplayName("слово найдено по wordId — возвращает список примеров")
        void getWordExamplesReturnsExamples() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            WordExample example = new WordExample();
            example.setId(5L);
            example.setSentence("The cat is here.");
            example.setTranslation("Кот тут.");
            example.setWord(word);
            word.getExamples().add(example);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));

            ResponseEntity<WordExamplesDto> response = dictionaryService.getWordExamples(userDetails, WORD_ID);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getExamples()).hasSize(1);
            assertThat(response.getBody().getExamples().getFirst().getId()).isEqualTo("5");
            assertThat(response.getBody().getExamples().getFirst().getText()).isEqualTo("The cat is here.");
            assertThat(response.getBody().getExamples().getFirst().getTranslation()).isEqualTo("Кот тут.");
        }

        /**
         * Проверяет, что при отсутствии слова выбрасывается исключение.
         */
        @Test
        @DisplayName("слово не найдено — выбрасывает WordNotFoundException")
        void getWordExamplesThrowsWhenNotFound() {
            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> dictionaryService.getWordExamples(userDetails, WORD_ID))
                    .isInstanceOf(WordNotFoundException.class);
        }

        /**
         * Проверяет, что при запросе чужого wordId выбрасывается исключение (контроль доступа).
         */
        @Test
        @DisplayName("слово принадлежит другому пользователю — WordNotFoundException")
        void getWordExamplesThrowsWhenForeignUser() {
            Word foreignWord = createWord(2L, "кот", "cat", WordStatus.NEW);
            when(wordRepository.findById(FOREIGN_WORD_ID)).thenReturn(Optional.of(foreignWord));

            assertThatThrownBy(() -> dictionaryService.getWordExamples(userDetails, FOREIGN_WORD_ID))
                    .isInstanceOf(WordNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteWord")
    class DeleteWord {

        /**
         * Проверяет успешное удаление слова из словаря без активной сессии.
         */
        @Test
        @DisplayName("слово существует, нет сессии — удаляет и возвращает success")
        void deleteWordSuccessNoSession() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("word.delete.success"), isNull(), eq(locale))).thenReturn("Слово удалено");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, WORD_ID, locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();
            assertThat(response.getBody().getMessage()).isEqualTo("Слово удалено");
            verify(wordRepository).delete(word);
        }

        /**
         * Проверяет, что при удалении слова, которое есть в активной сессии, сессия также удаляется.
         */
        @Test
        @DisplayName("слово в активной сессии (по wordId) — удаляет сессию")
        void deleteWordRemovesSessionIfWordInSession() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.LEARNING);

            StudySession session = new StudySession();
            StudyWord studyWord = new StudyWord();
            studyWord.setWordId(WORD_ID);
            session.setStudyWords(List.of(studyWord));

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
            when(messageSource.getMessage(eq("word.delete.success"), isNull(), eq(locale))).thenReturn("OK");

            dictionaryService.deleteWord(userDetails, WORD_ID, locale);

            verify(wordRepository).delete(word);
            verify(studySessionService).remove(1L);
        }

        /**
         * Проверяет, что при удалении несуществующего слова возвращается bad request.
         */
        @Test
        @DisplayName("слово не найдено — возвращает bad request")
        void deleteWordNotFound() {
            Locale locale = Locale.forLanguageTag("ru");
            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("error.word.not.found"), isNull(), eq(locale))).thenReturn("Не найдено");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, WORD_ID, locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().isSuccess()).isFalse();
        }

        /**
         * Проверяет, что слово чужого пользователя не удаляется — возвращается bad request.
         */
        @Test
        @DisplayName("слово чужого пользователя — bad request, ничего не удаляется")
        void deleteWordForeignUserReturnsBadRequest() {
            Locale locale = Locale.forLanguageTag("ru");
            Word foreignWord = createWord(2L, "кот", "cat", WordStatus.NEW);

            when(wordRepository.findById(FOREIGN_WORD_ID)).thenReturn(Optional.of(foreignWord));
            when(messageSource.getMessage(eq("error.word.not.found"), isNull(), eq(locale))).thenReturn("Не найдено");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, FOREIGN_WORD_ID, locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            verify(wordRepository, never()).delete(any(Word.class));
            verify(studySessionService, never()).remove(anyLong());
        }

        /**
         * Проверяет, что при наличии сессии без данного wordId сессия НЕ удаляется.
         */
        @Test
        @DisplayName("сессия без этого wordId — сессия не удаляется")
        void deleteWordSessionWithoutWordNotRemoved() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);

            StudySession session = new StudySession();
            StudyWord studyWord = new StudyWord();
            studyWord.setWordId(777L);
            session.setStudyWords(List.of(studyWord));

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
            when(messageSource.getMessage(eq("word.delete.success"), isNull(), eq(locale))).thenReturn("OK");

            dictionaryService.deleteWord(userDetails, WORD_ID, locale);

            verify(wordRepository).delete(word);
            verify(studySessionService, never()).remove(anyLong());
        }
    }

    @Nested
    @DisplayName("addWordExample")
    class AddWordExample {

        /**
         * Проверяет добавление примера к существующему слову по wordId.
         */
        @Test
        @DisplayName("слово найдено по wordId — добавляет пример и возвращает его с id")
        void addWordExampleSuccess() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));

            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setText("The cat sleeps.");

            when(wordExampleRepository.save(any(WordExample.class))).thenAnswer(invocation -> {
                WordExample arg = invocation.getArgument(0);
                arg.setId(42L);
                return arg;
            });

            ResponseEntity<WordExamplesDto.Example> response = dictionaryService.addWordExample(userDetails, WORD_ID, exampleDto);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getId()).isEqualTo("42");
            assertThat(response.getBody().getText()).isEqualTo("The cat sleeps.");
        }

        /**
         * Проверяет, что при отсутствии слова выбрасывается исключение.
         */
        @Test
        @DisplayName("слово не найдено — выбрасывает WordNotFoundException")
        void addWordExampleThrowsWhenNotFound() {
            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.empty());

            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setText("Example");

            assertThatThrownBy(() -> dictionaryService.addWordExample(userDetails, WORD_ID, exampleDto))
                    .isInstanceOf(WordNotFoundException.class);
        }

        /**
         * Проверяет, что при запросе чужого wordId пример не добавляется.
         */
        @Test
        @DisplayName("слово чужого пользователя — WordNotFoundException, пример не сохраняется")
        void addWordExampleThrowsWhenForeignUser() {
            Word foreignWord = createWord(2L, "кот", "cat", WordStatus.NEW);
            when(wordRepository.findById(FOREIGN_WORD_ID)).thenReturn(Optional.of(foreignWord));

            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setText("Example");

            assertThatThrownBy(() -> dictionaryService.addWordExample(userDetails, FOREIGN_WORD_ID, exampleDto))
                    .isInstanceOf(WordNotFoundException.class);
            verify(wordExampleRepository, never()).save(any(WordExample.class));
        }
    }

    @Nested
    @DisplayName("deleteWordExample")
    class DeleteWordExample {

        private static final Long EXAMPLE_ID = 5L;

        /**
         * Инвариант: delete зовётся на тот же объект, что вернул findById (без remapping),
         * а message в ответе читается из i18n-ключа word.example.delete.success.
         */
        @Test
        @DisplayName("слово и пример принадлежат пользователю — удаляет и возвращает success")
        void deletesExampleWhenBelongsToOwnedWord() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            word.setId(WORD_ID);

            WordExample example = new WordExample();
            example.setId(EXAMPLE_ID);
            example.setSentence("The cat sleeps.");
            example.setWord(word);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(wordExampleRepository.findById(EXAMPLE_ID)).thenReturn(Optional.of(example));
            when(messageSource.getMessage(eq("word.example.delete.success"), isNull(), eq(locale)))
                    .thenReturn("Пример удален");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWordExample(
                    userDetails, WORD_ID, EXAMPLE_ID, locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();
            assertThat(response.getBody().getMessage()).isEqualTo("Пример удален");
            verify(wordExampleRepository).delete(example);
        }

        /**
         * findOwnedWord должен срабатывать раньше любых обращений к примеру —
         * findById на example не вызывается, delete тоже.
         */
        @Test
        @DisplayName("слово чужого пользователя — WordNotFoundException, пример не запрашивается")
        void throwsWordNotFoundWhenWordIsNotOwned() {
            Locale locale = Locale.forLanguageTag("ru");
            Word foreignWord = createWord(2L, "кот", "cat", WordStatus.NEW);
            foreignWord.setId(FOREIGN_WORD_ID);

            when(wordRepository.findById(FOREIGN_WORD_ID)).thenReturn(Optional.of(foreignWord));

            assertThatThrownBy(() -> dictionaryService.deleteWordExample(
                    userDetails, FOREIGN_WORD_ID, EXAMPLE_ID, locale))
                    .isInstanceOf(WordNotFoundException.class);

            verify(wordExampleRepository, never()).findById(anyLong());
            verify(wordExampleRepository, never()).delete(any(WordExample.class));
        }

        /**
         * Тип исключения должен быть именно WordExampleNotFoundException, а не WordNotFoundException —
         * фиксируем разделение: слово найдено (findOwnedWord прошёл), но именно пример отсутствует.
         */
        @Test
        @DisplayName("пример не существует — WordExampleNotFoundException, delete не вызывается")
        void throwsWordExampleNotFoundWhenExampleMissing() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            word.setId(WORD_ID);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(wordExampleRepository.findById(EXAMPLE_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> dictionaryService.deleteWordExample(
                    userDetails, WORD_ID, EXAMPLE_ID, locale))
                    .isInstanceOf(WordExampleNotFoundException.class);

            verify(wordExampleRepository, never()).delete(any(WordExample.class));
        }

        /**
         * Защита от cross-word delete: пример существует, но привязан к другому слову.
         * Маппим в тот же WordExampleNotFoundException (404), не отдаём 403 —
         * чтобы по разнице кодов нельзя было перебрать чужие id.
         */
        @Test
        @DisplayName("пример принадлежит другому слову — WordExampleNotFoundException (cross-word delete)")
        void throwsWordExampleNotFoundWhenExampleBelongsToDifferentWord() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            word.setId(WORD_ID);

            Word otherWord = createWord(1L, "собака", "dog", WordStatus.NEW);
            otherWord.setId(WORD_ID + 100);

            WordExample example = new WordExample();
            example.setId(EXAMPLE_ID);
            example.setSentence("Dog runs.");
            example.setWord(otherWord);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(wordExampleRepository.findById(EXAMPLE_ID)).thenReturn(Optional.of(example));

            assertThatThrownBy(() -> dictionaryService.deleteWordExample(
                    userDetails, WORD_ID, EXAMPLE_ID, locale))
                    .isInstanceOf(WordExampleNotFoundException.class);

            verify(wordExampleRepository, never()).delete(any(WordExample.class));
        }
    }

    @Nested
    @DisplayName("changeTranslation")
    class ChangeTranslation {

        /**
         * Проверяет успешное изменение перевода слова по wordId.
         */
        @Test
        @DisplayName("слово найдено по wordId — обновляет перевод и возвращает ChangeTranslationResponse")
        void changeTranslationSuccess() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));

            AddTranslationRequest request = new AddTranslationRequest();
            request.setTranslation("котик");

            ResponseEntity<ChangeTranslationResponse> response = dictionaryService.changeTranslation(userDetails, WORD_ID, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();
            assertThat(response.getBody().getWord().getWord()).isEqualTo("cat");
            assertThat(response.getBody().getWord().getTranslation()).isEqualTo("котик");
            verify(wordRepository).save(word);
        }

        /**
         * Проверяет, что при отсутствии слова выбрасывается исключение.
         */
        @Test
        @DisplayName("слово не найдено — выбрасывает WordNotFoundException")
        void changeTranslationThrowsWhenNotFound() {
            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.empty());

            AddTranslationRequest request = new AddTranslationRequest();
            request.setTranslation("test");

            assertThatThrownBy(() -> dictionaryService.changeTranslation(userDetails, WORD_ID, request))
                    .isInstanceOf(WordNotFoundException.class);
        }

        /**
         * Проверяет, что чужой wordId не позволяет переписать перевод.
         */
        @Test
        @DisplayName("слово чужого пользователя — WordNotFoundException, save не вызывается")
        void changeTranslationThrowsWhenForeignUser() {
            Word foreignWord = createWord(2L, "кот", "cat", WordStatus.NEW);
            when(wordRepository.findById(FOREIGN_WORD_ID)).thenReturn(Optional.of(foreignWord));

            AddTranslationRequest request = new AddTranslationRequest();
            request.setTranslation("захват");

            assertThatThrownBy(() -> dictionaryService.changeTranslation(userDetails, FOREIGN_WORD_ID, request))
                    .isInstanceOf(WordNotFoundException.class);
            verify(wordRepository, never()).save(any(Word.class));
        }
    }

    @Nested
    @DisplayName("getAudioFileById")
    class GetAudioFileById {

        /**
         * Проверяет получение аудиофайла по id.
         */
        @Test
        @DisplayName("аудио найдено — возвращает байты с корректными заголовками")
        void getAudioFileByIdSuccess() {
            WordAudio audio = new WordAudio();
            audio.setId(10L);
            audio.setAudioData(new byte[]{1, 2, 3});
            when(audioService.findById(10L)).thenReturn(audio);

            ResponseEntity<?> response = dictionaryService.getAudioFileById(10L);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getHeaders().getContentType().toString()).isEqualTo("audio/mpeg");
            assertThat(response.getHeaders().getContentLength()).isEqualTo(3);
            assertThat(response.getBody()).isEqualTo(new byte[]{1, 2, 3});
        }
    }

    @Nested
    @DisplayName("getAudio")
    class GetAudio {

        /**
         * Проверяет получение аудио для слова из словаря пользователя по wordId:
         * метод ищет Word в репозитории, вызывает ensureAudio и возвращает плоский WordAudioDto.
         */
        @Test
        @DisplayName("слово в словаре — возвращает плоский WordAudioDto через ensureAudio")
        void getAudioReturnsDto() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(wordAudioService.ensureAudio(word)).thenReturn(word.getWordAudio());

            ResponseEntity<?> response = dictionaryService.getAudio(userDetails, WORD_ID);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            WordAudioDto body = (WordAudioDto) response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getId()).isEqualTo(10L);
            assertThat(body.getAudioData()).containsExactly((byte) 1, (byte) 2, (byte) 3);
            verify(wordAudioService).ensureAudio(word);
            verify(wordAudioService, never()).getAudio(anyString(), anyString());
        }

        /**
         * Проверяет, что для несуществующего wordId — WordNotFoundException и ensureAudio не зовётся.
         */
        @Test
        @DisplayName("слово не найдено — выбрасывает WordNotFoundException и не зовёт ensureAudio")
        void getAudioThrowsWhenWordNotFound() {
            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> dictionaryService.getAudio(userDetails, WORD_ID))
                    .isInstanceOf(WordNotFoundException.class);

            verify(wordAudioService, never()).ensureAudio(any(Word.class));
        }

        /**
         * Проверяет, что аудио чужого wordId не возвращается — WordNotFoundException.
         */
        @Test
        @DisplayName("слово чужого пользователя — WordNotFoundException, ensureAudio не зовётся")
        void getAudioThrowsWhenForeignUser() {
            Word foreignWord = createWord(2L, "кот", "cat", WordStatus.NEW);
            when(wordRepository.findById(FOREIGN_WORD_ID)).thenReturn(Optional.of(foreignWord));

            assertThatThrownBy(() -> dictionaryService.getAudio(userDetails, FOREIGN_WORD_ID))
                    .isInstanceOf(WordNotFoundException.class);
            verify(wordAudioService, never()).ensureAudio(any(Word.class));
        }

        /**
         * Проверяет, что для слов с null audio (не-TTS языки) возвращается 204 No Content.
         */
        @Test
        @DisplayName("ensureAudio возвращает null — 204 No Content")
        void getAudioReturnsNoContentWhenAudioNull() {
            Word word = createWord(1L, "cat", "кот", WordStatus.NEW);
            word.setWordAudio(null);

            when(wordRepository.findById(WORD_ID)).thenReturn(Optional.of(word));
            when(wordAudioService.ensureAudio(word)).thenReturn(null);

            ResponseEntity<?> response = dictionaryService.getAudio(userDetails, WORD_ID);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
            assertThat(response.getBody()).isNull();
        }
    }

    private Word createWord(Long userId, String userLangWord, String studyLangWord, WordStatus status) {
        Word word = new Word();
        word.setId(1L);
        word.setUserId(userId);
        word.setUserLangWord(userLangWord);
        word.setStudyLangWord(studyLangWord);
        word.setStatus(status);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());
        word.setExamples(new ArrayList<>());

        WordAudio audio = new WordAudio();
        audio.setId(10L);
        audio.setAudioData(new byte[]{1, 2, 3});
        word.setWordAudio(audio);

        return word;
    }
}
