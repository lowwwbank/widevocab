package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.study.MainScreenResponse;
import com.betgroup.backend.dtos.study.SelectedWordsRequest;
import com.betgroup.backend.dtos.study.WordDto;
import com.betgroup.backend.dtos.study.check_request.ChooseAnswerCheckRequest;
import com.betgroup.backend.dtos.study.check_request.ListenWordCheckRequest;
import com.betgroup.backend.dtos.study.check_request.SpellingInputCheckRequest;
import com.betgroup.backend.dtos.study.check_request.StatusResponse;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.AudioService;
import com.betgroup.backend.service.ScreenService;
import com.betgroup.backend.service.StudyService;
import com.betgroup.backend.service.StudySessionService;
import com.betgroup.backend.service.UserDictionaryStatsService;
import com.betgroup.backend.service.WordAudioService;
import com.betgroup.backend.service.WordsService;
import com.betgroup.backend.exception_handling.StudySessionNotFoundException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.exception_handling.YandexApiException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link StudyService}.
 * Покрывают: ленивую подгрузку аудио при построении сессии (addWordsToStudy),
 * проверку ответа в упражнении «Выбрать ответ» при дублирующихся переводах,
 * сброс сессии при смене режима study↔repeat, старт study-сессии
 * (main-экран при отсутствии новых слов, ADD_WORD при наличии хотя бы одного)
 * и NFC-нормализацию ответа в упражнении «Прослушать слово».
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StudyService: юнит-тесты")
class StudyServiceTest {

    @Mock
    private StudySessionService studySessionService;

    @Mock
    private ScreenService screenService;

    @Mock
    private WordsService wordsService;

    @Mock
    private AudioService audioService;

    @Mock
    private WordAudioService wordAudioService;

    @Mock
    private UserDictionaryStatsService userDictionaryStatsService;

    @Spy
    private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private StudyService studyService;

    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("addWordsToStudy")
    class AddWordsToStudy {

        /**
         * Проверяет, что при добавлении слов в сессию для каждого слова вызывается
         * {@code wordAudioService.ensureAudio} и создаётся соответствующий {@code StudyWord}.
         */
        @Test
        @DisplayName("для каждого слова вызывается ensureAudio, все StudyWord добавлены в сессию")
        void addWordsCallsEnsureAudioForEachWord() {
            StudySession session = new StudySession();
            session.setUserId(1L);
            session.setStudyLanguage("en");
            session.setNativeLanguage("ru");
            session.setCurrentStage(ExerciseStage.ADD_WORD);

            Word catWord = createWord(10L, "cat", true);
            Word dogWord = createWord(20L, "dog", true);

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
            when(wordsService.findByIdForUser(1L, 10L, "en", "ru")).thenReturn(Optional.of(catWord));
            when(wordsService.findByIdForUser(1L, 20L, "en", "ru")).thenReturn(Optional.of(dogWord));

            SelectedWordsRequest request = new SelectedWordsRequest();
            request.setSelectedWords(List.of(createWordDto(10L), createWordDto(20L)));

            studyService.addWordsToStudy(userDetails, request);

            verify(wordAudioService).ensureAudio(catWord);
            verify(wordAudioService).ensureAudio(dogWord);
            verify(wordAudioService, times(2)).ensureAudio(any(Word.class));
            assertThat(session.getStudyWords()).hasSize(2);
            assertThat(session.getStudyWords())
                    .extracting("wordId")
                    .containsExactly(10L, 20L);
            assertThat(session.getCurrentStage()).isEqualTo(ExerciseStage.REMEMBER_WORD);
            verify(studySessionService).save(session);
        }

        /**
         * Проверяет устойчивость к падению Yandex: если {@code ensureAudio} бросает исключение,
         * сессия всё равно строится, остальные слова обрабатываются, StudyWord создаются.
         */
        @Test
        @DisplayName("ensureAudio падает на одном слове — сессия продолжается, все StudyWord создаются")
        void addWordsContinuesOnEnsureAudioFailure() {
            StudySession session = new StudySession();
            session.setUserId(1L);
            session.setStudyLanguage("en");
            session.setNativeLanguage("ru");
            session.setCurrentStage(ExerciseStage.ADD_WORD);

            Word catWord = createWord(10L, "cat", false);
            Word dogWord = createWord(20L, "dog", true);

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
            when(wordsService.findByIdForUser(1L, 10L, "en", "ru")).thenReturn(Optional.of(catWord));
            when(wordsService.findByIdForUser(1L, 20L, "en", "ru")).thenReturn(Optional.of(dogWord));
            doThrow(new YandexApiException(YandexApiException.ErrorCode.SYNTHESIS_FAILED)).when(wordAudioService).ensureAudio(catWord);

            SelectedWordsRequest request = new SelectedWordsRequest();
            request.setSelectedWords(List.of(createWordDto(10L), createWordDto(20L)));

            studyService.addWordsToStudy(userDetails, request);

            verify(wordAudioService).ensureAudio(catWord);
            verify(wordAudioService).ensureAudio(dogWord);
            assertThat(session.getStudyWords()).hasSize(2);
            assertThat(session.getStudyWords())
                    .extracting("word")
                    .containsExactly("cat", "dog");
            assertThat(session.getCurrentStage()).isEqualTo(ExerciseStage.REMEMBER_WORD);
            verify(studySessionService).save(session);
        }
    }

    private Word createWord(Long id, String studyLangWord, boolean withAudio) {
        Word word = new Word();
        word.setId(id);
        word.setUserId(1L);
        word.setStudyLangWord(studyLangWord);
        word.setUserLangWord("перевод-" + studyLangWord);
        word.setStatus(WordStatus.NEW);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());
        if (withAudio) {
            WordAudio audio = new WordAudio();
            audio.setId(id * 100);
            word.setWordAudio(audio);
        }
        return word;
    }

    private WordDto createWordDto(Long wordId) {
        WordDto dto = new WordDto();
        dto.setWordId(wordId);
        return dto;
    }

    @Nested
    @DisplayName("checkChooseAnswer: дубликаты переводов")
    class CheckChooseAnswerDuplicates {

        /**
         * Проверяет, что при двух записях с одинаковым studyLangWord ("cell") и разными wordId
         * завершение одного wordId не помечает второй: в currentCompletedWords попадает только
         * отвеченный wordId, переход этапа не выполняется. После ответа по второму wordId —
         * этап переключается и множество очищается.
         */
        @Test
        @DisplayName("две записи 'cell' с разными wordId — завершаются независимо по wordId")
        void chooseAnswerCompletesByWordIdNotText() {
            StudySession session = new StudySession();
            session.setUserId(1L);
            session.setStudyLanguage("en");
            session.setNativeLanguage("ru");
            session.setCurrentStage(ExerciseStage.CHOOSE_ANSWER);

            StudyWord first = new StudyWord();
            first.setWordId(100L);
            first.setWord("cell");
            first.setTranslation("клетка");

            StudyWord second = new StudyWord();
            second.setWordId(200L);
            second.setWord("cell");
            second.setTranslation("камера");

            session.getStudyWords().add(first);
            session.getStudyWords().add(second);

            Word cellBiology = createWord(100L, "cell", false);
            cellBiology.setUserLangWord("клетка");
            Word cellPrison = createWord(200L, "cell", false);
            cellPrison.setUserLangWord("камера");

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
            when(wordsService.findByIdForUser(1L, 100L, "en", "ru")).thenReturn(Optional.of(cellBiology));
            when(wordsService.findByIdForUser(1L, 200L, "en", "ru")).thenReturn(Optional.of(cellPrison));

            ChooseAnswerCheckRequest firstReq = new ChooseAnswerCheckRequest();
            firstReq.setWordId(100L);
            firstReq.setSelectedOptions("клетка");
            studyService.checkChooseAnswer(userDetails, firstReq);

            assertThat(session.getCurrentCompletedWords()).containsExactly(100L);
            assertThat(session.getCurrentStage()).isEqualTo(ExerciseStage.CHOOSE_ANSWER);

            ChooseAnswerCheckRequest secondReq = new ChooseAnswerCheckRequest();
            secondReq.setWordId(200L);
            secondReq.setSelectedOptions("камера");
            studyService.checkChooseAnswer(userDetails, secondReq);

            assertThat(session.getCurrentCompletedWords()).isEmpty();
            assertThat(session.getCurrentStage()).isEqualTo(ExerciseStage.SPELLING_INPUT);
        }
    }

    @Nested
    @DisplayName("getNextScreen: сброс сессии при смене режима")
    class GetNextScreenModeMismatch {

        /**
         * Проверяет, что при живой study-сессии и запросе /study-repeat/next-screen
         * старая сессия удаляется, а новая создаётся в режиме повторения с первым
         * этапом CHOOSE_ANSWER.
         */
        @Test
        @DisplayName("сбрасывает study-сессию при запросе repeat и создаёт новую repeat-сессию")
        void resetsStudySessionWhenRepeatRequested() {
            StudySession oldSession = new StudySession();
            oldSession.setUserId(1L);
            oldSession.setStudyLanguage("en");
            oldSession.setNativeLanguage("ru");
            oldSession.setRepeat(false);
            oldSession.setCurrentStage(ExerciseStage.ADD_WORD);

            Word repeatWord = createWord(10L, "cat", true);

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(oldSession));
            when(screenService.getListWordDtos(userDetails, "repeat", 0))
                    .thenReturn(List.of(createWordDto(10L)));
            when(wordsService.findByIdForUser(1L, 10L, "en", "ru")).thenReturn(Optional.of(repeatWord));

            studyService.getNextScreen(userDetails, true);

            verify(studySessionService).remove(1L);

            ArgumentCaptor<StudySession> sessionCaptor = ArgumentCaptor.forClass(StudySession.class);
            verify(studySessionService).save(sessionCaptor.capture());
            StudySession newSession = sessionCaptor.getValue();
            assertThat(newSession.isRepeat()).isTrue();
            assertThat(newSession.getCurrentStage()).isEqualTo(ExerciseStage.CHOOSE_ANSWER);
        }

        /**
         * Проверяет, что при живой repeat-сессии и запросе /study/next-screen
         * старая сессия удаляется, а новая создаётся в режиме изучения с первым
         * этапом ADD_WORD.
         */
        @Test
        @DisplayName("сбрасывает repeat-сессию при запросе study и создаёт новую study-сессию")
        void resetsRepeatSessionWhenStudyRequested() {
            StudySession oldSession = new StudySession();
            oldSession.setUserId(1L);
            oldSession.setStudyLanguage("en");
            oldSession.setNativeLanguage("ru");
            oldSession.setRepeat(true);
            oldSession.setCurrentStage(ExerciseStage.CHOOSE_ANSWER);

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(oldSession));
            when(screenService.getListWordDtos(userDetails, "new", 0))
                    .thenReturn(List.of(createWordDto(10L), createWordDto(20L),
                            createWordDto(30L), createWordDto(40L)));

            studyService.getNextScreen(userDetails, false);

            verify(studySessionService).remove(1L);

            ArgumentCaptor<StudySession> sessionCaptor = ArgumentCaptor.forClass(StudySession.class);
            verify(studySessionService).save(sessionCaptor.capture());
            StudySession newSession = sessionCaptor.getValue();
            assertThat(newSession.isRepeat()).isFalse();
            assertThat(newSession.getCurrentStage()).isEqualTo(ExerciseStage.ADD_WORD);
        }

        /**
         * Проверяет, что при совпадении режима (study/study) существующая сессия
         * не трогается и сохранение не вызывается.
         */
        @Test
        @DisplayName("не сбрасывает сессию при совпадении режима (study)")
        void doesNotResetWhenModeMatchesStudy() {
            StudySession session = new StudySession();
            session.setUserId(1L);
            session.setStudyLanguage("en");
            session.setNativeLanguage("ru");
            session.setRepeat(false);
            session.setCurrentStage(ExerciseStage.ADD_WORD);

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));

            studyService.getNextScreen(userDetails, false);

            verify(studySessionService, never()).remove(anyLong());
            verify(studySessionService, never()).save(any(StudySession.class));
            assertThat(session.getCurrentStage()).isEqualTo(ExerciseStage.ADD_WORD);
        }

        /**
         * Проверяет, что при совпадении режима (repeat/repeat) существующая сессия
         * не трогается и сохранение не вызывается.
         */
        @Test
        @DisplayName("не сбрасывает сессию при совпадении режима (repeat)")
        void doesNotResetWhenModeMatchesRepeat() {
            StudySession session = new StudySession();
            session.setUserId(1L);
            session.setStudyLanguage("en");
            session.setNativeLanguage("ru");
            session.setRepeat(true);
            session.setCurrentStage(ExerciseStage.CHOOSE_ANSWER);

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));

            studyService.getNextScreen(userDetails, true);

            verify(studySessionService, never()).remove(anyLong());
            verify(studySessionService, never()).save(any(StudySession.class));
            assertThat(session.getCurrentStage()).isEqualTo(ExerciseStage.CHOOSE_ANSWER);
        }

        /**
         * Проверяет, что сброс выполняется до проверки наличия слов:
         * если слов для повторения нет, сессия всё равно удаляется и возвращается main-экран.
         */
        @Test
        @DisplayName("при смене режима сбрасывает сессию даже когда слов для новой сессии нет")
        void resetsSessionEvenWhenNoWordsForNewMode() {
            StudySession oldSession = new StudySession();
            oldSession.setUserId(1L);
            oldSession.setStudyLanguage("en");
            oldSession.setNativeLanguage("ru");
            oldSession.setRepeat(false);
            oldSession.setCurrentStage(ExerciseStage.ADD_WORD);

            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(oldSession));
            when(screenService.getListWordDtos(userDetails, "repeat", 0)).thenReturn(List.of());

            studyService.getNextScreen(userDetails, true);

            verify(studySessionService).remove(1L);
            verify(studySessionService, never()).save(any(StudySession.class));
        }
    }

    @Nested
    @DisplayName("getNextScreen: старт study-сессии")
    class GetNextScreenStudyStart {

        /**
         * Проверяет, что study-сессия не создаётся, когда у пользователя нет новых слов.
         */
        @Test
        @DisplayName("возвращает main-экран, когда новых слов нет")
        void returnsMainWhenNoNewWords() {
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.empty());
            when(screenService.getListWordDtos(userDetails, "new", 0)).thenReturn(List.of());

            Object body = studyService.getNextScreen(userDetails, false).getBody();

            assertThat(body).isInstanceOf(MainScreenResponse.class);
            verify(studySessionService, never()).save(any(StudySession.class));
        }

        /**
         * Проверяет, что study-сессия создаётся даже при единственном NEW-слове —
         * прежний порог «5+ слов» снят, контракт hasMoreWords отвечает за UX exhausted-state
         * на стороне клиента.
         */
        @Test
        @DisplayName("создаёт ADD_WORD-сессию при наличии хотя бы одного нового слова")
        void startsAddWordSessionWithSingleNewWord() {
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.empty());
            when(screenService.getListWordDtos(userDetails, "new", 0))
                    .thenReturn(List.of(createWordDto(10L)));

            studyService.getNextScreen(userDetails, false);

            ArgumentCaptor<StudySession> sessionCaptor = ArgumentCaptor.forClass(StudySession.class);
            verify(studySessionService).save(sessionCaptor.capture());
            StudySession created = sessionCaptor.getValue();
            assertThat(created.isRepeat()).isFalse();
            assertThat(created.getCurrentStage()).isEqualTo(ExerciseStage.ADD_WORD);
            assertThat(created.getStudyLanguage()).isEqualTo("en");
            assertThat(created.getNativeLanguage()).isEqualTo("ru");
        }
    }

    @Nested
    @DisplayName("checkListenWord: NFC-нормализация ответа")
    class CheckListenWordNormalization {

        @BeforeEach
        void setUp() {
            StudySession session = new StudySession();
            session.setUserId(1L);
            session.setCurrentStage(ExerciseStage.LISTEN_WORD);
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
        }

        /**
         * Sanity: точное совпадение слова — прежнее поведение equalsIgnoreCase
         * не регрессировало после введения NFC-нормализации.
         */
        @Test
        @DisplayName("точное совпадение слова — sanity check")
        void acceptsExactMatch() {
            Word word = createWord(10L, "cat", false);
            when(wordsService.findByIdForUser(1L, 10L, "en", "ru")).thenReturn(Optional.of(word));

            ListenWordCheckRequest request = new ListenWordCheckRequest();
            request.setWordId(10L);
            request.setText("cat");

            ResponseEntity<?> response = studyService.checkListenWord(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isTrue();
        }

        /**
         * Инвариант NFC: decomposed форма (e + U+0301 combining acute) и precomposed
         * (U+00E9) должны считаться одной и той же буквой при сравнении.
         */
        @Test
        @DisplayName("decomposed é (e + U+0301) принимается для precomposed эталона")
        void acceptsDecomposedDiacriticAsPrecomposed() {
            Word word = createWord(20L, "café", false);
            when(wordsService.findByIdForUser(1L, 20L, "en", "ru")).thenReturn(Optional.of(word));

            ListenWordCheckRequest request = new ListenWordCheckRequest();
            request.setWordId(20L);
            request.setText("café");

            ResponseEntity<?> response = studyService.checkListenWord(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isTrue();
        }

        /**
         * Защита от Turkish-style локалей: переключение системного Locale не должно
         * ломать case-insensitive сравнение — используется Locale.ROOT.
         */
        @Test
        @DisplayName("Über принимается для эталона über (case-insensitive через Locale.ROOT)")
        void acceptsCaseInsensitiveDiacritic() {
            Word word = createWord(30L, "über", false);
            when(wordsService.findByIdForUser(1L, 30L, "en", "ru")).thenReturn(Optional.of(word));

            ListenWordCheckRequest request = new ListenWordCheckRequest();
            request.setWordId(30L);
            request.setText("Über");

            ResponseEntity<?> response = studyService.checkListenWord(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isTrue();
        }

        /**
         * Контрактный негатив: NFC не превращает диакритику в шум — пропуск умляута
         * («ubermut» вместо «übermut») остаётся ошибкой.
         */
        @Test
        @DisplayName("ubermut отклоняется для эталона übermut — диакритика обязательна")
        void rejectsAnswerMissingDiacritic() {
            Word word = createWord(40L, "übermut", false);
            when(wordsService.findByIdForUser(1L, 40L, "en", "ru")).thenReturn(Optional.of(word));

            ListenWordCheckRequest request = new ListenWordCheckRequest();
            request.setWordId(40L);
            request.setText("ubermut");

            ResponseEntity<?> response = studyService.checkListenWord(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isFalse();
        }
    }

    @Nested
    @DisplayName("checkSpellingInput: один финальный submit на собранное слово")
    class CheckSpellingInput {

        private StudySession session;

        @BeforeEach
        void setUp() {
            session = new StudySession();
            session.setUserId(1L);
            session.setCurrentStage(ExerciseStage.SPELLING_INPUT);
            session.setStudyWords(List.of(
                    studyWordOf(10L, "book"),
                    studyWordOf(20L, "café"),
                    studyWordOf(30L, "übermut"),
                    studyWordOf(40L, "house")
            ));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));
        }

        /**
         * Happy path: целое слово совпадает с эталоном, processWordExercise
         * вызывается с check=true → инкрементируется correctAnswersCount,
         * сессия сохраняется.
         */
        @Test
        @DisplayName("text совпадает со studyLangWord → status=true, correctAnswersCount инкрементирован")
        void returnsTrueWhenTextEqualsStudyLangWord() {
            Word word = createWord(10L, "book", false);
            when(wordsService.findByIdForUser(1L, 10L, "en", "ru")).thenReturn(Optional.of(word));

            SpellingInputCheckRequest request = new SpellingInputCheckRequest();
            request.setWordId(10L);
            request.setText("book");

            ResponseEntity<?> response = studyService.checkSpellingInput(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isTrue();
            assertThat(session.getCorrectAnswersCount()).isEqualTo(1);
            assertThat(session.getMistakesCount()).isZero();
            verify(studySessionService).save(session);
        }

        /**
         * Mismatch: целое слово не совпадает с эталоном, processWordExercise
         * вызывается с check=false → инкрементируется mistakesCount.
         */
        @Test
        @DisplayName("text не совпадает со studyLangWord → status=false, mistakesCount инкрементирован")
        void returnsFalseWhenTextDiffersFromStudyLangWord() {
            Word word = createWord(40L, "house", false);
            when(wordsService.findByIdForUser(1L, 40L, "en", "ru")).thenReturn(Optional.of(word));

            SpellingInputCheckRequest request = new SpellingInputCheckRequest();
            request.setWordId(40L);
            request.setText("horse");

            ResponseEntity<?> response = studyService.checkSpellingInput(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isFalse();
            assertThat(session.getMistakesCount()).isEqualTo(1);
            assertThat(session.getCorrectAnswersCount()).isZero();
            verify(studySessionService).save(session);
        }

        /**
         * Case-insensitive: BOOK ≈ book через Locale.ROOT.toLowerCase в normalize.
         */
        @Test
        @DisplayName("BOOK принимается для эталона book (case-insensitive через Locale.ROOT)")
        void acceptsCaseInsensitiveMatch() {
            Word word = createWord(10L, "book", false);
            when(wordsService.findByIdForUser(1L, 10L, "en", "ru")).thenReturn(Optional.of(word));

            SpellingInputCheckRequest request = new SpellingInputCheckRequest();
            request.setWordId(10L);
            request.setText("BOOK");

            ResponseEntity<?> response = studyService.checkSpellingInput(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isTrue();
        }

        /**
         * Инвариант NFC: decomposed форма é (e + U+0301 combining acute) и precomposed
         * (U+00E9) должны считаться одной и той же буквой. Параллель с одноимённым
         * тестом из CheckListenWordNormalization.
         */
        @Test
        @DisplayName("decomposed é (e + U+0301) принимается для precomposed эталона")
        void acceptsDecomposedDiacriticAsPrecomposed() {
            Word word = createWord(20L, "café", false);
            when(wordsService.findByIdForUser(1L, 20L, "en", "ru")).thenReturn(Optional.of(word));

            SpellingInputCheckRequest request = new SpellingInputCheckRequest();
            request.setWordId(20L);
            request.setText("café");

            ResponseEntity<?> response = studyService.checkSpellingInput(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isTrue();
        }

        /**
         * Контрактный негатив: NFC не превращает диакритику в шум — пропуск умляута
         * (cafe вместо café) остаётся ошибкой.
         */
        @Test
        @DisplayName("cafe отклоняется для эталона café — диакритика обязательна")
        void rejectsAnswerMissingDiacritic() {
            Word word = createWord(20L, "café", false);
            when(wordsService.findByIdForUser(1L, 20L, "en", "ru")).thenReturn(Optional.of(word));

            SpellingInputCheckRequest request = new SpellingInputCheckRequest();
            request.setWordId(20L);
            request.setText("cafe");

            ResponseEntity<?> response = studyService.checkSpellingInput(userDetails, request);
            StatusResponse body = (StatusResponse) response.getBody();

            assertThat(body.isStatus()).isFalse();
            assertThat(session.getMistakesCount()).isEqualTo(1);
        }

        /**
         * Сессия не найдена → StudySessionNotFoundException.
         * Отдельный setUp в @Nested перебиваем локальным mock'ом.
         */
        @Test
        @DisplayName("сессия не найдена → StudySessionNotFoundException")
        void throwsStudySessionNotFoundWhenSessionMissing() {
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.empty());

            SpellingInputCheckRequest request = new SpellingInputCheckRequest();
            request.setWordId(10L);
            request.setText("book");

            assertThatThrownBy(() -> studyService.checkSpellingInput(userDetails, request))
                    .isInstanceOf(StudySessionNotFoundException.class);
        }

        /**
         * Слово не в словаре пользователя → WordNotFoundException.
         */
        @Test
        @DisplayName("слово не в словаре пользователя → WordNotFoundException")
        void throwsWordNotFoundWhenWordNotInUserDictionary() {
            when(wordsService.findByIdForUser(1L, 999L, "en", "ru")).thenReturn(Optional.empty());

            SpellingInputCheckRequest request = new SpellingInputCheckRequest();
            request.setWordId(999L);
            request.setText("book");

            assertThatThrownBy(() -> studyService.checkSpellingInput(userDetails, request))
                    .isInstanceOf(WordNotFoundException.class);
        }

        private StudyWord studyWordOf(Long wordId, String word) {
            StudyWord sw = new StudyWord();
            sw.setWordId(wordId);
            sw.setWord(word);
            sw.setTranslation("перевод-" + word);
            return sw;
        }
    }
}
