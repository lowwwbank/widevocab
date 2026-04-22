package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.study.ResultResponse;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.UserDictionaryRepository;
import com.betgroup.backend.repository.UserRepository;
import com.betgroup.backend.repository.UserWeeklyXpRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.StudyService;
import com.betgroup.backend.service.StudySessionService;
import com.betgroup.backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Интеграционные тесты агрегации полного earnedXp в ResultResponse.
 * Покрывают 4 сценария приёмки из ТЗ (задача 1 — "Корректный XP на экране Result"):
 * sessionXpTotal должно совпадать с суммой всех начислений в user.total_xp и user_weekly_xp.
 * Коэффициенты XP — дефолты из LeaderboardXpProperties (2 / 10 / 20 / 15 / 30).
 */
@DisplayName("Leaderboard XP aggregation: интеграционные тесты RESULT")
class LeaderboardXpAggregationTestsIT extends BaseIntegrationTest {

    @Autowired
    private StudyService studyService;

    @Autowired
    private StudySessionService studySessionService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDictionaryRepository userDictionaryRepository;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private AudioRepository audioRepository;

    @Autowired
    private UserWeeklyXpRepository userWeeklyXpRepository;

    private User user;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        wordRepository.deleteAll();
        userDictionaryRepository.deleteAll();
        audioRepository.deleteAll();

        user = createUser();
        userDetails = new CustomUserDetails(
                user.getId(), user.getEmail(), user.getPassword(),
                user.getNativeLanguage(), user.getStudyLanguage(), Role.USER);
    }

    /**
     * Study-сессия 5 NEW слов, 20 правильных ответов, 0 ошибок, дневной план НЕ закрыт.
     * Ожидаемо: 20 × 2 (correctAnswers) + 15 (perfect) + 5 × 10 (wordToLearning) = 105 XP.
     */
    @Test
    @DisplayName("study 5 NEW слов, perfect, daily goal не закрыт → 105 XP")
    @Transactional
    void studyFiveNewWordsPerfectNoGoal() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, /*correct*/ 20, /*mistakes*/ 0, /*isRepeat*/ false);

        ResultResponse result = executeResult(false);

        assertThat(result.getEarnedXp()).isEqualTo(40 + 15 + 50);
        assertThat(result.isPerfectBonus()).isTrue();
        assertThatUserXpIncreasedBy(105);
    }

    /**
     * Study-сессия 5 NEW слов, 20 правильных ответов, 0 ошибок, дневной план закрывается.
     * Ожидаемо: 105 (как выше) + 30 (dailyGoal) = 135 XP.
     */
    @Test
    @DisplayName("study 5 NEW слов, perfect, закрыли daily goal → 135 XP")
    @Transactional
    void studyFiveNewWordsPerfectWithGoalClosed() {
        setDailyGoal(5);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, /*correct*/ 20, /*mistakes*/ 0, /*isRepeat*/ false);

        ResultResponse result = executeResult(false);

        assertThat(result.getEarnedXp()).isEqualTo(40 + 15 + 50 + 30);
        assertThatUserXpIncreasedBy(135);
    }

    /**
     * Repeat-сессия 5 слов LEARNING, 10 правильных ответов, 0 ошибок.
     * Ожидаемо: 10 × 2 + 15 (perfect) + 5 × 20 (wordToLearned) = 135 XP.
     * Dailygoal в repeat не триггерится (learnWord вызывается только в study).
     */
    @Test
    @DisplayName("repeat 5 LEARNING слов, perfect → 135 XP")
    @Transactional
    void repeatFiveLearningWordsPerfect() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.LEARNING, 1);
        seedResultSession(words, /*correct*/ 10, /*mistakes*/ 0, /*isRepeat*/ true);

        ResultResponse result = executeResult(true);

        assertThat(result.getEarnedXp()).isEqualTo(20 + 15 + 100);
        assertThat(result.isPerfectBonus()).isTrue();
        assertThatUserXpIncreasedBy(135);
    }

    /**
     * Repeat-сессия 5 слов LEARNING, 10 правильных, 3 ошибки.
     * Ожидаемо: 10 × 2 + 5 × 20 = 120 XP (без perfect bonus).
     */
    @Test
    @DisplayName("repeat 5 LEARNING слов, 3 ошибки → 120 XP (без perfect bonus)")
    @Transactional
    void repeatFiveLearningWordsWithMistakes() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.LEARNING, 1);
        seedResultSession(words, /*correct*/ 10, /*mistakes*/ 3, /*isRepeat*/ true);

        ResultResponse result = executeResult(true);

        assertThat(result.getEarnedXp()).isEqualTo(20 + 100);
        assertThat(result.isPerfectBonus()).isFalse();
        assertThatUserXpIncreasedBy(120);
    }

    private ResultResponse executeResult(boolean isRepeat) {
        ResponseEntity<?> response = studyService.getNextScreen(userDetails, isRepeat, Locale.forLanguageTag("ru"));
        assertThat(response.getBody()).isInstanceOf(ResultResponse.class);
        return (ResultResponse) response.getBody();
    }

    private void assertThatUserXpIncreasedBy(long expected) {
        User reloaded = userRepository.findById(user.getId()).orElseThrow();
        assertThat(reloaded.getTotalXp()).isEqualTo(expected);

        LocalDate weekStart = currentWeekStart();
        Optional<Integer> weeklyXp = userWeeklyXpRepository.findXp(user.getId(), weekStart);
        assertThat(weeklyXp).contains((int) expected);
    }

    private LocalDate currentWeekStart() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        int diff = today.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        return today.minusDays(diff);
    }

    private User createUser() {
        AuthRequest req = new AuthRequest();
        req.setLogin("lb_xp_" + System.nanoTime());
        req.setEmail("lb_xp_" + System.nanoTime() + "@test.com");
        req.setPassword("TestPass1!");
        req.setLanguage("ru");
        return userService.createNewUser(req);
    }

    private void setDailyGoal(int goal) {
        UserDictionary dict = new UserDictionary();
        dict.setUserId(user.getId());
        dict.setStudyLanguage("en");
        dict.setNativeLanguage("ru");
        dict.setDailyWordGoal(goal);
        dict.setLearnedWordsToday(0);
        dict.setLearningDays(0);
        dict.setAveragePacePerDay(0);
        dict.setLastResetDate(LocalDate.now());
        userDictionaryRepository.save(dict);
    }

    private List<Word> createWords(int count, WordStatus status, int repeatCount) {
        List<Word> saved = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Word word = new Word();
            word.setUserId(user.getId());
            word.setStudyLangWord("word_" + i + "_" + System.nanoTime());
            word.setUserLangWord("слово_" + i);
            word.setStudyLanguage("en");
            word.setNativeLanguage("ru");
            word.setStatus(status);
            word.setRepeatCount(repeatCount);
            word.setCreatedAt(Instant.now());
            saved.add(wordRepository.save(word));
        }
        return saved;
    }

    private void seedResultSession(List<Word> words, int correct, int mistakes, boolean isRepeat) {
        StudySession session = new StudySession();
        session.setUserId(user.getId());
        session.setStudyLanguage("en");
        session.setNativeLanguage("ru");
        session.setCurrentStage(ExerciseStage.RESULT);
        session.setRepeat(isRepeat);
        session.setCorrectAnswersCount(correct);
        session.setMistakesCount(mistakes);
        for (Word w : words) {
            StudyWord sw = new StudyWord();
            sw.setWordId(w.getId());
            sw.setWord(w.getStudyLangWord());
            sw.setTranslation(w.getUserLangWord());
            session.getStudyWords().add(sw);
        }
        studySessionService.save(session);
    }
}
