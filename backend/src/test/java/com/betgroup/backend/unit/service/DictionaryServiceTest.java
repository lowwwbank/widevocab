package com.betgroup.backend.unit.service;

import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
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
 * Проверяют логику работы со словарём пользователя: получение списка, удаление слов,
 * управление примерами, изменение перевода и получение аудио.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DictionaryService: юнит-тесты")
class DictionaryServiceTest {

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

    @InjectMocks
    private DictionaryService dictionaryService;

    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en");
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
            UserDictionary userDictionary = new UserDictionary();
            userDictionary.setTotalInDictionary(1);

            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("learned"), eq("LEARNED")))
                    .thenReturn(List.of(word));
            when(userDictionaryStatsService.findById(1L)).thenReturn(userDictionary);

            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 10, "learned", userDetails);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getDictionary()).hasSize(1);
            assertThat(response.getBody().getDictionary().getFirst().getLangTo()).isEqualTo("hello");
            assertThat(response.getBody().getTotal()).isEqualTo(1);
        }

        /**
         * Проверяет получение словаря без фильтра по статусу.
         */
        @Test
        @DisplayName("без фильтра — sortBy=all, status=null")
        void getDictionaryWithoutFilter() {
            UserDictionary userDictionary = new UserDictionary();
            userDictionary.setTotalInDictionary(0);

            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("all"), isNull()))
                    .thenReturn(List.of());
            when(userDictionaryStatsService.findById(1L)).thenReturn(userDictionary);

            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 10, "all", userDetails);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getDictionary()).isEmpty();
        }

        /**
         * Проверяет корректный маппинг полей слова в DictionaryEntry.
         */
        @Test
        @DisplayName("маппинг — поля Word корректно отображаются в DictionaryEntry")
        void getDictionaryMapsFieldsCorrectly() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            WordExample example = new WordExample();
            example.setSentence("The cat is sleeping.");
            example.setWord(word);
            word.getExamples().add(example);

            UserDictionary userDictionary = new UserDictionary();
            userDictionary.setTotalInDictionary(1);

            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("new"), eq("NEW")))
                    .thenReturn(List.of(word));
            when(userDictionaryStatsService.findById(1L)).thenReturn(userDictionary);

            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 10, "new", userDetails);

            DictionaryListResponse.DictionaryEntry entry = response.getBody().getDictionary().getFirst();
            assertThat(entry.getLangFrom()).isEqualTo("кот");
            assertThat(entry.getLangTo()).isEqualTo("cat");
            assertThat(entry.getStatus()).isEqualTo("new");
            assertThat(entry.getAudioId()).isEqualTo(10L);
            assertThat(entry.getExamples()).containsExactly("The cat is sleeping.");
        }

        /**
         * Проверяет фильтр по статусу repeat (LEARNING).
         */
        @Test
        @DisplayName("фильтр repeat — передаёт статус LEARNING")
        void getDictionaryWithRepeatFilter() {
            UserDictionary userDictionary = new UserDictionary();
            userDictionary.setTotalInDictionary(0);

            when(wordRepository.findByUserIdWithOffset(eq(1L), eq("en"), eq("ru"), eq(0), eq(10), eq("repeat"), eq("LEARNING")))
                    .thenReturn(List.of());
            when(userDictionaryStatsService.findById(1L)).thenReturn(userDictionary);

            dictionaryService.getDictionary(0, 10, "repeat", userDetails);

            verify(wordRepository).findByUserIdWithOffset(1L, "en", "ru", 0, 10, "repeat", "LEARNING");
        }
    }

    @Nested
    @DisplayName("getWordExamples")
    class GetWordExamples {

        /**
         * Проверяет получение примеров для существующего слова.
         */
        @Test
        @DisplayName("слово найдено — возвращает список примеров")
        void getWordExamplesReturnsExamples() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            WordExample example = new WordExample();
            example.setId(5L);
            example.setSentence("The cat is here.");
            example.setTranslation("Кот тут.");
            example.setWord(word);
            word.getExamples().add(example);

            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

            ResponseEntity<WordExamplesDto> response = dictionaryService.getWordExamples(userDetails, "cat");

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
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> dictionaryService.getWordExamples(userDetails, "xyz"))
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

            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("word.delete.success"), isNull(), eq(locale))).thenReturn("Слово удалено");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, "cat", locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();
            assertThat(response.getBody().getMessage()).isEqualTo("Слово удалено");
            verify(wordRepository).delete(word);
            verify(userDictionaryStatsService).removeWord(1L, WordStatus.NEW);
        }

        /**
         * Проверяет, что при удалении слова, которое есть в активной сессии, сессия также удаляется.
         */
        @Test
        @DisplayName("слово существует и в активной сессии — удаляет сессию")
        void deleteWordRemovesSessionIfWordInSession() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.LEARNING);

            StudySession session = new StudySession();
            StudyWord studyWord = new StudyWord();
            studyWord.setWord("cat");
            session.setStudyWords(List.of(studyWord));

            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
            when(messageSource.getMessage(eq("word.delete.success"), isNull(), eq(locale))).thenReturn("OK");

            dictionaryService.deleteWord(userDetails, "cat", locale);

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
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("error.word.not.found"), isNull(), eq(locale))).thenReturn("Не найдено");

            ResponseEntity<SuccessApiResponse> response = dictionaryService.deleteWord(userDetails, "xyz", locale);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().isSuccess()).isFalse();
        }

        /**
         * Проверяет, что при наличии сессии без данного слова сессия НЕ удаляется.
         */
        @Test
        @DisplayName("слово существует, сессия без этого слова — сессия не удаляется")
        void deleteWordSessionWithoutWordNotRemoved() {
            Locale locale = Locale.forLanguageTag("ru");
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);

            StudySession session = new StudySession();
            StudyWord studyWord = new StudyWord();
            studyWord.setWord("dog");
            session.setStudyWords(List.of(studyWord));

            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
            when(messageSource.getMessage(eq("word.delete.success"), isNull(), eq(locale))).thenReturn("OK");

            dictionaryService.deleteWord(userDetails, "cat", locale);

            verify(wordRepository).delete(word);
            verify(studySessionService, never()).remove(anyLong());
        }
    }

    @Nested
    @DisplayName("addWordExample")
    class AddWordExample {

        /**
         * Проверяет добавление примера к существующему слову.
         */
        @Test
        @DisplayName("слово найдено — добавляет пример и возвращает его с id")
        void addWordExampleSuccess() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);

            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setText("The cat sleeps.");

            WordExample savedExample = new WordExample();
            savedExample.setId(42L);
            savedExample.setSentence("The cat sleeps.");

            when(wordExampleRepository.save(any(WordExample.class))).thenAnswer(invocation -> {
                WordExample arg = invocation.getArgument(0);
                arg.setId(42L);
                return arg;
            });

            ResponseEntity<WordExamplesDto.Example> response = dictionaryService.addWordExample(userDetails, "cat", exampleDto);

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
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());

            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setText("Example");

            assertThatThrownBy(() -> dictionaryService.addWordExample(userDetails, "xyz", exampleDto))
                    .isInstanceOf(WordNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("changeTranslation")
    class ChangeTranslation {

        /**
         * Проверяет успешное изменение перевода слова.
         */
        @Test
        @DisplayName("слово найдено — обновляет перевод и возвращает ChangeTranslationResponse")
        void changeTranslationSuccess() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));

            AddTranslationRequest request = new AddTranslationRequest();
            request.setTranslation("котик");

            ResponseEntity<ChangeTranslationResponse> response = dictionaryService.changeTranslation(userDetails, "cat", request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().isSuccess()).isTrue();
            assertThat(response.getBody().getWord().getTranslation()).isEqualTo("котик");
            verify(wordRepository).save(word);
        }

        /**
         * Проверяет, что при отсутствии слова выбрасывается исключение.
         */
        @Test
        @DisplayName("слово не найдено — выбрасывает WordNotFoundException")
        void changeTranslationThrowsWhenNotFound() {
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());

            AddTranslationRequest request = new AddTranslationRequest();
            request.setTranslation("test");

            assertThatThrownBy(() -> dictionaryService.changeTranslation(userDetails, "xyz", request))
                    .isInstanceOf(WordNotFoundException.class);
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
         * Проверяет получение аудио для слова из словаря пользователя: метод ищет Word в репозитории,
         * вызывает ensureAudio и возвращает плоский WordAudioDto, не утекающий JPA-сущность.
         */
        @Test
        @DisplayName("слово в словаре — возвращает плоский WordAudioDto через ensureAudio")
        void getAudioReturnsDto() {
            Word word = createWord(1L, "кот", "cat", WordStatus.NEW);

            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "cat", "en", "ru")).thenReturn(Optional.of(word));
            when(wordAudioService.ensureAudio(word)).thenReturn(word.getWordAudio());

            ResponseEntity<?> response = dictionaryService.getAudio(userDetails, "cat");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            WordAudioDto body = (WordAudioDto) response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getId()).isEqualTo(10L);
            assertThat(body.getAudioData()).containsExactly((byte) 1, (byte) 2, (byte) 3);
            verify(wordAudioService).ensureAudio(word);
            verify(wordAudioService, never()).getAudio(anyString(), anyString());
        }

        /**
         * Проверяет, что для слова вне словаря пользователя выбрасывается WordNotFoundException —
         * попытки синтезировать аудио для произвольных слов не происходит.
         */
        @Test
        @DisplayName("слово не в словаре — выбрасывает WordNotFoundException и не зовёт ensureAudio")
        void getAudioThrowsWhenWordNotInDictionary() {
            when(wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(1L, "xyz", "en", "ru")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> dictionaryService.getAudio(userDetails, "xyz"))
                    .isInstanceOf(WordNotFoundException.class);

            verify(wordAudioService, never()).ensureAudio(any(Word.class));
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
