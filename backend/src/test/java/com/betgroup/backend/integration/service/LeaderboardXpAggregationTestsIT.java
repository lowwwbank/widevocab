package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.study.ResultResponse;
import com.betgroup.backend.dtos.study.ResultState;
import com.betgroup.backend.dtos.study.XpBreakdownItem;
import com.betgroup.backend.dtos.study.XpBreakdownType;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Интеграционные тесты агрегации полного earnedXp и xpBreakdown в ResultResponse.
 * Покрывают сценарии приёмки из ТЗ: study/repeat × perfect/with-mistakes,
 * mastery-бонус, дневная цель, инвариант earnedXp == sum(xpBreakdown[].amount).
 * Коэффициенты XP — дефолты из LeaderboardXpProperties (3 / 15 / 10 / 50 / 25 / 50).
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
     * Study-сессия 5 NEW слов, 20 правильных, 0 ошибок, daily goal не закрыт.
     * Ожидаемо: 20 × 3 (correct) + 5 × 15 (new_words) + 25 (perfect) = 160 XP.
     */
    @Test
    @DisplayName("STUDY_PERFECT без daily goal: 60+75+25 = 160 XP")
    @Transactional
    void studyPerfectWithoutDailyGoal() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, /*correct*/ 20, /*mistakes*/ 0, /*isRepeat*/ false);

        ResultResponse result = executeResult(false);

        assertThat(result.getResultState()).isEqualTo(ResultState.STUDY_PERFECT);
        assertThat(result.getEarnedXp()).isEqualTo(60 + 75 + 25);
        assertThat(result.isPerfectBonus()).isTrue();
        assertThat(result.getCleanCorrectAnswersCount()).isEqualTo(20);
        assertThat(result.getWordsCount()).isEqualTo(5);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatBreakdownTypesInOrder(result,
                XpBreakdownType.CORRECT_ANSWERS,
                XpBreakdownType.NEW_WORDS,
                XpBreakdownType.PERFECT_SESSION);
        assertThatUserXpIncreasedBy(160);
    }

    /**
     * Study-сессия 5 NEW слов, 20 правильных, 0 ошибок, daily goal закрывается на этой сессии.
     * Ожидаемо: 60 + 75 + 25 + 50 (daily_goal) = 210 XP.
     */
    @Test
    @DisplayName("STUDY_PERFECT с закрытием daily goal: 60+75+25+50 = 210 XP")
    @Transactional
    void studyPerfectWithDailyGoalClosed() {
        setDailyGoal(5);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, /*correct*/ 20, /*mistakes*/ 0, /*isRepeat*/ false);

        ResultResponse result = executeResult(false);

        assertThat(result.getResultState()).isEqualTo(ResultState.STUDY_PERFECT);
        assertThat(result.getEarnedXp()).isEqualTo(60 + 75 + 25 + 50);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatBreakdownTypesInOrder(result,
                XpBreakdownType.CORRECT_ANSWERS,
                XpBreakdownType.NEW_WORDS,
                XpBreakdownType.PERFECT_SESSION,
                XpBreakdownType.DAILY_GOAL);
        assertThatUserXpIncreasedBy(210);
    }

    /**
     * Study-сессия 5 NEW слов, 7 ошибок, 20 правильных. cleanCorrect = 13.
     * Ожидаемо: 13 × 3 + 5 × 15 = 39 + 75 = 114 XP. Без perfect/daily_goal.
     */
    @Test
    @DisplayName("STUDY_WITH_MISTAKES: cleanCorrect = max(20-7, 0) = 13, без бонусов → 114 XP")
    @Transactional
    void studyWithMistakesUsesCleanCorrect() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, /*correct*/ 20, /*mistakes*/ 7, /*isRepeat*/ false);

        ResultResponse result = executeResult(false);

        assertThat(result.getResultState()).isEqualTo(ResultState.STUDY_WITH_MISTAKES);
        assertThat(result.getCleanCorrectAnswersCount()).isEqualTo(13);
        assertThat(result.isPerfectBonus()).isFalse();
        assertThat(result.getEarnedXp()).isEqualTo(39 + 75);
        assertThatBreakdownSumsToEarnedXp(result);
        XpBreakdownItem correctRow = findRow(result, XpBreakdownType.CORRECT_ANSWERS);
        assertThat(correctRow.count()).isEqualTo(13);
        assertThat(correctRow.unitAmount()).isEqualTo(3);
        assertThat(findRowOptional(result, XpBreakdownType.PERFECT_SESSION)).isEmpty();
        assertThat(findRowOptional(result, XpBreakdownType.DAILY_GOAL)).isEmpty();
        assertThatUserXpIncreasedBy(114);
    }

    /**
     * Mistakes >= correct: cleanCorrect = 0, correct_answers строка не сериализуется.
     * Ожидаемо: 5 × 15 (new_words) = 75 XP.
     */
    @Test
    @DisplayName("mistakes >= correct: cleanCorrect == 0, correct_answers строка отсутствует → 75 XP")
    @Transactional
    void studyMistakesExceedCorrect() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, /*correct*/ 3, /*mistakes*/ 5, /*isRepeat*/ false);

        ResultResponse result = executeResult(false);

        assertThat(result.getCleanCorrectAnswersCount()).isZero();
        assertThat(result.getEarnedXp()).isEqualTo(75);
        assertThat(findRowOptional(result, XpBreakdownType.CORRECT_ANSWERS)).isEmpty();
        assertThat(findRow(result, XpBreakdownType.NEW_WORDS).amount()).isEqualTo(75);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatUserXpIncreasedBy(75);
    }

    /**
     * Repeat-сессия 5 LEARNING (repeatCount=1, mastery недостижим), 10 правильных, 0 ошибок.
     * Ожидаемо: 10 × 3 + 5 × 10 + 25 = 105 XP. Daily_goal в repeat не начисляется.
     */
    @Test
    @DisplayName("REPEAT_PERFECT без mastery: 30+50+25 = 105 XP, daily_goal не начисляется")
    @Transactional
    void repeatPerfectNoMastery() {
        setDailyGoal(5);
        List<Word> words = createWords(5, WordStatus.LEARNING, 1);
        seedResultSession(words, /*correct*/ 10, /*mistakes*/ 0, /*isRepeat*/ true);

        ResultResponse result = executeResult(true);

        assertThat(result.getResultState()).isEqualTo(ResultState.REPEAT_PERFECT);
        assertThat(result.getEarnedXp()).isEqualTo(30 + 50 + 25);
        assertThat(result.isPerfectBonus()).isTrue();
        assertThat(findRow(result, XpBreakdownType.REVIEWED_WORDS).count()).isEqualTo(5);
        assertThat(findRowOptional(result, XpBreakdownType.WORD_MASTERED)).isEmpty();
        assertThat(findRowOptional(result, XpBreakdownType.DAILY_GOAL)).isEmpty();
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatUserXpIncreasedBy(105);
    }

    /**
     * Repeat-сессия 5 LEARNING (repeatCount=8 → после инкремента 9 → mastery),
     * 10 правильных, 0 ошибок. Все 5 слов получают reviewed_words и word_mastered одновременно.
     * Ожидаемо: 10 × 3 + 5 × 10 + 5 × 50 + 25 = 30 + 50 + 250 + 25 = 355 XP.
     */
    @Test
    @DisplayName("REPEAT_PERFECT с mastery всех слов: 30+50+250+25 = 355 XP")
    @Transactional
    void repeatPerfectAllMastered() {
        List<Word> words = createWords(5, WordStatus.LEARNING, 8);
        seedResultSession(words, /*correct*/ 10, /*mistakes*/ 0, /*isRepeat*/ true);

        ResultResponse result = executeResult(true);

        assertThat(result.getEarnedXp()).isEqualTo(30 + 50 + 250 + 25);
        XpBreakdownItem mastered = findRow(result, XpBreakdownType.WORD_MASTERED);
        assertThat(mastered.count()).isEqualTo(5);
        assertThat(mastered.unitAmount()).isEqualTo(50);
        assertThat(mastered.amount()).isEqualTo(250);
        assertThatBreakdownTypesInOrder(result,
                XpBreakdownType.CORRECT_ANSWERS,
                XpBreakdownType.REVIEWED_WORDS,
                XpBreakdownType.WORD_MASTERED,
                XpBreakdownType.PERFECT_SESSION);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatUserXpIncreasedBy(355);
    }

    /**
     * Repeat-сессия 5 LEARNING (repeatCount=1), 10 правильных, 3 ошибки. cleanCorrect = 7.
     * Ожидаемо: 7 × 3 + 5 × 10 = 21 + 50 = 71 XP. Без perfect.
     */
    @Test
    @DisplayName("REPEAT_WITH_MISTAKES: 21+50 = 71 XP, без perfect")
    @Transactional
    void repeatWithMistakes() {
        List<Word> words = createWords(5, WordStatus.LEARNING, 1);
        seedResultSession(words, /*correct*/ 10, /*mistakes*/ 3, /*isRepeat*/ true);

        ResultResponse result = executeResult(true);

        assertThat(result.getResultState()).isEqualTo(ResultState.REPEAT_WITH_MISTAKES);
        assertThat(result.getEarnedXp()).isEqualTo(21 + 50);
        assertThat(result.isPerfectBonus()).isFalse();
        assertThat(findRowOptional(result, XpBreakdownType.PERFECT_SESSION)).isEmpty();
        assertThat(findRow(result, XpBreakdownType.CORRECT_ANSWERS).count()).isEqualTo(7);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatUserXpIncreasedBy(71);
    }

    private ResultResponse executeResult(boolean isRepeat) {
        ResponseEntity<?> response = studyService.getNextScreen(userDetails, isRepeat);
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

    /**
     * Проверяет инвариант ТЗ: earnedXp == sum(xpBreakdown[].amount).
     */
    private void assertThatBreakdownSumsToEarnedXp(ResultResponse result) {
        int sum = result.getXpBreakdown().stream().mapToInt(XpBreakdownItem::amount).sum();
        assertThat(result.getEarnedXp())
                .as("earnedXp должно равняться сумме amount всех элементов xpBreakdown")
                .isEqualTo(sum);
        assertThat(result.getXpBreakdown())
                .as("элементы с amount == 0 не сериализуются")
                .allMatch(item -> item.amount() > 0);
    }

    /**
     * Проверяет, что breakdown содержит ровно эти типы и в указанном порядке.
     */
    private void assertThatBreakdownTypesInOrder(ResultResponse result, XpBreakdownType... expected) {
        assertThat(result.getXpBreakdown())
                .extracting(XpBreakdownItem::type)
                .containsExactly(expected);
    }

    private XpBreakdownItem findRow(ResultResponse result, XpBreakdownType type) {
        return findRowOptional(result, type)
                .orElseThrow(() -> new AssertionError("Не найдена строка breakdown типа " + type));
    }

    private Optional<XpBreakdownItem> findRowOptional(ResultResponse result, XpBreakdownType type) {
        return result.getXpBreakdown().stream().filter(i -> i.type() == type).findFirst();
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
