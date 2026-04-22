package com.betgroup.backend.unit.service;

import com.betgroup.backend.cofig.LeaderboardXpProperties;
import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.UserDictionaryRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.LeaderboardService;
import com.betgroup.backend.service.UserDictionaryStatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link UserDictionaryStatsService}.
 * Проверяют derive-подсчёт через WordRepository, ленивый сброс дневного счётчика
 * и скоуп по языковой паре.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserDictionaryStatsService: юнит-тесты")
class UserDictionaryStatsServiceTest {

    private static final Long USER_ID = 1L;
    private static final String STUDY_LANG = "en";
    private static final String NATIVE_LANG = "ru";
    private static final LocalDate TODAY = LocalDate.of(2026, 4, 18);

    @Mock
    private UserDictionaryRepository userDictionaryRepository;

    @Mock
    private WordRepository wordRepository;

    @Mock
    private LeaderboardService leaderboardService;

    private UserDictionaryStatsService statsService;

    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(TODAY.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        LeaderboardXpProperties xpProperties = new LeaderboardXpProperties();
        statsService = new UserDictionaryStatsService(userDictionaryRepository, wordRepository,
                leaderboardService, xpProperties, fixedClock);
        userDetails = new CustomUserDetails(USER_ID, "test@mail.com", "pass", NATIVE_LANG, STUDY_LANG, Role.USER);
    }

    @Nested
    @DisplayName("getStudyStatus")
    class GetStudyStatus {

        /**
         * Проверяет derive-подсчёт totalInDictionary/totalLearned/wordsToRepeat через WordRepository.
         */
        @Test
        @DisplayName("возвращает derived-счётчики из WordRepository по языковой паре")
        void deriveCountersFromWordRepository() {
            UserDictionary dict = dictWith(5, 2, TODAY, 3, 1.5);
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.of(dict));
            when(wordRepository.countByLanguagePair(USER_ID, STUDY_LANG, NATIVE_LANG)).thenReturn(42L);
            when(wordRepository.countLearnedByLanguagePair(USER_ID, STUDY_LANG, NATIVE_LANG)).thenReturn(10L);
            when(wordRepository.countByLanguagePairAndStatus(USER_ID, STUDY_LANG, NATIVE_LANG, WordStatus.LEARNING)).thenReturn(7L);

            ResponseEntity<StudyStatus> response = statsService.getStudyStatus(userDetails);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            StudyStatus body = response.getBody();
            assertThat(body.getDailyWordGoal()).isEqualTo(5);
            assertThat(body.getLearnedWordsToday()).isEqualTo(2);
            assertThat(body.getTotalInDictionary()).isEqualTo(42);
            assertThat(body.getTotalLearned()).isEqualTo(10);
            assertThat(body.getWordsToRepeat()).isEqualTo(7);
            assertThat(body.getAveragePacePerDay()).isEqualTo(1);
        }

        /**
         * Проверяет ленивое создание записи при первом обращении на новую языковую пару.
         */
        @Test
        @DisplayName("нет записи для пары — создаёт новую с дефолтами и сохраняет")
        void createsEntryLazilyOnFirstAccess() {
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.empty());
            when(userDictionaryRepository.save(any(UserDictionary.class))).thenAnswer(inv -> inv.getArgument(0));

            statsService.getStudyStatus(userDetails);

            ArgumentCaptor<UserDictionary> captor = ArgumentCaptor.forClass(UserDictionary.class);
            verify(userDictionaryRepository).save(captor.capture());
            UserDictionary created = captor.getValue();
            assertThat(created.getUserId()).isEqualTo(USER_ID);
            assertThat(created.getStudyLanguage()).isEqualTo(STUDY_LANG);
            assertThat(created.getNativeLanguage()).isEqualTo(NATIVE_LANG);
            assertThat(created.getDailyWordGoal()).isEqualTo(5);
            assertThat(created.getLearnedWordsToday()).isZero();
            assertThat(created.getLearningDays()).isZero();
        }

        /**
         * Проверяет, что дневной счётчик сбрасывается при смене last_reset_date на сегодня.
         */
        @Test
        @DisplayName("last_reset_date < сегодня — learnedWordsToday сбрасывается в 0")
        void resetsLearnedWordsTodayOnNewDay() {
            UserDictionary dict = dictWith(5, 3, TODAY.minusDays(1), 2, 1.0);
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.of(dict));
            when(userDictionaryRepository.save(any(UserDictionary.class))).thenAnswer(inv -> inv.getArgument(0));

            ResponseEntity<StudyStatus> response = statsService.getStudyStatus(userDetails);

            assertThat(response.getBody().getLearnedWordsToday()).isZero();
            assertThat(dict.getLearnedWordsToday()).isZero();
            assertThat(dict.getLastResetDate()).isEqualTo(TODAY);
            verify(userDictionaryRepository).save(dict);
        }

        /**
         * Проверяет, что при совпадении last_reset_date с сегодняшним днём сброс не происходит.
         */
        @Test
        @DisplayName("last_reset_date = сегодня — сброс не выполняется")
        void doesNotResetWhenAlreadyToday() {
            UserDictionary dict = dictWith(5, 4, TODAY, 2, 1.0);
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.of(dict));

            ResponseEntity<StudyStatus> response = statsService.getStudyStatus(userDetails);

            assertThat(response.getBody().getLearnedWordsToday()).isEqualTo(4);
            verify(userDictionaryRepository, never()).save(any(UserDictionary.class));
        }

        /**
         * Проверяет сброс при last_reset_date = null (запись никогда не использовалась).
         */
        @Test
        @DisplayName("last_reset_date = null — считается устаревшим, сбрасывает и ставит сегодня")
        void resetsWhenLastResetDateNull() {
            UserDictionary dict = dictWith(5, 0, null, 0, 0.0);
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.of(dict));
            when(userDictionaryRepository.save(any(UserDictionary.class))).thenAnswer(inv -> inv.getArgument(0));

            statsService.getStudyStatus(userDetails);

            assertThat(dict.getLastResetDate()).isEqualTo(TODAY);
            verify(userDictionaryRepository).save(dict);
        }
    }

    @Nested
    @DisplayName("learnWord")
    class LearnWord {

        /**
         * Проверяет увеличение learnedWordsToday и инкремент learningDays на первом слове дня.
         */
        @Test
        @DisplayName("первое слово дня — инкрементирует learnedWordsToday и learningDays")
        void firstWordOfDayIncrementsLearningDays() {
            UserDictionary dict = dictWith(5, 0, TODAY, 3, 2.0);
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.of(dict));

            statsService.learnWord(USER_ID, STUDY_LANG, NATIVE_LANG);

            assertThat(dict.getLearnedWordsToday()).isEqualTo(1);
            assertThat(dict.getLearningDays()).isEqualTo(4);
            verify(userDictionaryRepository).save(dict);
        }

        /**
         * Проверяет, что последующие слова в тот же день не увеличивают learningDays.
         */
        @Test
        @DisplayName("слова в том же дне — learningDays не меняется")
        void sameDayDoesNotIncrementLearningDays() {
            UserDictionary dict = dictWith(5, 2, TODAY, 4, 1.5);
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.of(dict));

            statsService.learnWord(USER_ID, STUDY_LANG, NATIVE_LANG);

            assertThat(dict.getLearnedWordsToday()).isEqualTo(3);
            assertThat(dict.getLearningDays()).isEqualTo(4);
        }

        /**
         * Проверяет ленивое создание записи при learnWord на ещё не посещённую пару.
         */
        @Test
        @DisplayName("нет записи для пары — создаёт новую, начинает с learningDays=1 и learnedWordsToday=1")
        void createsEntryLazilyOnLearn() {
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.empty());
            when(userDictionaryRepository.save(any(UserDictionary.class))).thenAnswer(inv -> inv.getArgument(0));

            statsService.learnWord(USER_ID, STUDY_LANG, NATIVE_LANG);

            ArgumentCaptor<UserDictionary> captor = ArgumentCaptor.forClass(UserDictionary.class);
            verify(userDictionaryRepository, org.mockito.Mockito.atLeastOnce()).save(captor.capture());
            UserDictionary last = captor.getValue();
            assertThat(last.getStudyLanguage()).isEqualTo(STUDY_LANG);
            assertThat(last.getNativeLanguage()).isEqualTo(NATIVE_LANG);
            assertThat(last.getLearnedWordsToday()).isEqualTo(1);
            assertThat(last.getLearningDays()).isEqualTo(1);
        }

        /**
         * Проверяет сброс дневного счётчика перед инкрементом при смене дня.
         */
        @Test
        @DisplayName("last_reset_date вчерашний — сбрасывает и инкрементирует с 0 до 1")
        void resetsBeforeIncrementOnNewDay() {
            UserDictionary dict = dictWith(5, 7, TODAY.minusDays(1), 10, 1.2);
            when(userDictionaryRepository.findByUserIdAndStudyLanguageAndNativeLanguage(USER_ID, STUDY_LANG, NATIVE_LANG))
                    .thenReturn(Optional.of(dict));

            statsService.learnWord(USER_ID, STUDY_LANG, NATIVE_LANG);

            assertThat(dict.getLearnedWordsToday()).isEqualTo(1);
            assertThat(dict.getLearningDays()).isEqualTo(11);
            assertThat(dict.getLastResetDate()).isEqualTo(TODAY);
        }
    }

    private UserDictionary dictWith(int dailyGoal, int learnedToday, LocalDate lastReset, int learningDays, double avgPace) {
        UserDictionary dict = new UserDictionary();
        dict.setId(100L);
        dict.setUserId(USER_ID);
        dict.setStudyLanguage(STUDY_LANG);
        dict.setNativeLanguage(NATIVE_LANG);
        dict.setDailyWordGoal(dailyGoal);
        dict.setLearnedWordsToday(learnedToday);
        dict.setLastResetDate(lastReset);
        dict.setLearningDays(learningDays);
        dict.setAveragePacePerDay(avgPace);
        return dict;
    }
}
