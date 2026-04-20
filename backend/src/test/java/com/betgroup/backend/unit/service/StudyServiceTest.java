package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.study.SelectedWordsRequest;
import com.betgroup.backend.dtos.study.WordDto;
import com.betgroup.backend.dtos.study.check_request.ChooseAnswerCheckRequest;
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
import org.springframework.context.MessageSource;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link StudyService}.
 * Проверяют интеграцию ленивой подгрузки аудио при построении учебной сессии.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StudyService: юнит-тесты")
class StudyServiceTest {

    @Mock
    private StudySessionService studySessionService;

    @Mock
    private MessageSource messageSource;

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
}
