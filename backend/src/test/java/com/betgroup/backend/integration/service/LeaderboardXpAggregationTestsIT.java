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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Интеграционные тесты агрегации earnedXp/xpBreakdown и адаптивного repeat в ResultResponse.
 * Покрывают per-word качество (тиры), градиентный XP за слово, session-бонусы
 * (perfect/good), mastery только при чистом advance, мягкий откат repeat_count
 * (advance +1 / hold 0 / demote −1) и инвариант earnedXp == Σ xpBreakdown[].amount.
 * Коэффициенты XP — из application.properties (15 / 10 / 10 / 5 / 50 / 50 / 25 / 50).
 */
@DisplayName("Leaderboard XP aggregation: интеграционные тесты RESULT (per-word качество)")
class LeaderboardXpAggregationTestsIT extends BaseIntegrationTest {

    private static final ExerciseStage[] CHECKING_STAGES = {
            ExerciseStage.CHOOSE_ANSWER, ExerciseStage.SPELLING_INPUT,
            ExerciseStage.LISTEN_WORD, ExerciseStage.MAKE_PAIRS
    };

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
     * Study, 5 NEW слов, 0 промахов, daily goal не закрыт.
     * Ожидаемо: 5 × 15 (new_words) + 50 (perfect) = 125 XP. Все слова → LEARNING, rc=1.
     */
    @Test
    @DisplayName("STUDY_PERFECT без daily goal: 75 + 50 = 125 XP, все слова LEARNING rc=1")
    @Transactional
    void studyPerfectWithoutDailyGoal() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, false, Map.of());

        ResultResponse result = executeResult(false);

        assertThat(result.getResultState()).isEqualTo(ResultState.STUDY_PERFECT);
        assertThat(result.getEarnedXp()).isEqualTo(75 + 50);
        assertThat(result.isPerfectBonus()).isTrue();
        assertThat(result.getPerfectWordsCount()).isEqualTo(5);
        assertThat(result.getWordsCount()).isEqualTo(5);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatBreakdownTypesInOrder(result,
                XpBreakdownType.NEW_WORDS, XpBreakdownType.PERFECT_SESSION);
        assertThat(findRow(result, XpBreakdownType.NEW_WORDS).count()).isNull();
        assertThat(findRow(result, XpBreakdownType.NEW_WORDS).unitAmount()).isNull();
        words.forEach(w -> {
            Word reloaded = reload(w);
            assertThat(reloaded.getStatus()).isEqualTo(WordStatus.LEARNING);
            assertThat(reloaded.getRepeatCount()).isEqualTo(1);
        });
        assertThatUserXpIncreasedBy(125);
    }

    /**
     * Study, 5 NEW слов, 0 промахов, daily goal закрывается.
     * Ожидаемо: 75 + 50 (perfect) + 50 (daily_goal) = 175 XP.
     */
    @Test
    @DisplayName("STUDY_PERFECT с закрытием daily goal: 75 + 50 + 50 = 175 XP")
    @Transactional
    void studyPerfectWithDailyGoalClosed() {
        setDailyGoal(5);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, false, Map.of());

        ResultResponse result = executeResult(false);

        assertThat(result.getEarnedXp()).isEqualTo(75 + 50 + 50);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatBreakdownTypesInOrder(result,
                XpBreakdownType.NEW_WORDS, XpBreakdownType.PERFECT_SESSION, XpBreakdownType.DAILY_GOAL);
        assertThatUserXpIncreasedBy(175);
    }

    /**
     * Study, 5 NEW слов, градиентный XP по тирам:
     * 2 × perfect(15) + 1 × clean(15) + 1 × acceptable(10) + 1 × dirty(0) = 55 XP.
     * Промах-стадия 3 у одного слова → ни perfect, ни good. Все слова → LEARNING.
     */
    @Test
    @DisplayName("STUDY_WITH_MISTAKES: градиентный new_words 55 XP, dirty слово 0 XP, все LEARNING")
    @Transactional
    void studyGradientXpByTier() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        Map<Long, Integer> mistakes = new HashMap<>();
        mistakes.put(words.get(2).getId(), 1); // clean
        mistakes.put(words.get(3).getId(), 2); // acceptable
        mistakes.put(words.get(4).getId(), 3); // dirty
        seedResultSession(words, false, mistakes);

        ResultResponse result = executeResult(false);

        assertThat(result.getResultState()).isEqualTo(ResultState.STUDY_WITH_MISTAKES);
        assertThat(result.getPerfectWordsCount()).isEqualTo(2);
        assertThat(result.getCleanWordsCount()).isEqualTo(1);
        assertThat(result.getAcceptableWordsCount()).isEqualTo(1);
        assertThat(result.getDirtyWordsCount()).isEqualTo(1);
        assertThat(result.getEarnedXp()).isEqualTo(55);
        assertThat(findRow(result, XpBreakdownType.NEW_WORDS).amount()).isEqualTo(55);
        assertThat(findRowOptional(result, XpBreakdownType.PERFECT_SESSION)).isEmpty();
        assertThat(findRowOptional(result, XpBreakdownType.GOOD_SESSION)).isEmpty();
        assertThatBreakdownSumsToEarnedXp(result);
        words.forEach(w -> assertThat(reload(w).getStatus()).isEqualTo(WordStatus.LEARNING));
        assertThatUserXpIncreasedBy(55);
    }

    /**
     * Study, 5 NEW, ровно у одного слова 1 промах-стадия, у остальных 0 → good_session.
     * Ожидаемо: 5 × 15 (все ≤ 1 → полный XP) + 25 (good) = 100 XP.
     */
    @Test
    @DisplayName("STUDY good_session: у всех ≤ 1 промах → 75 + 25 = 100 XP")
    @Transactional
    void studyGoodSessionWhenMaxOneMistake() {
        setDailyGoal(100);
        List<Word> words = createWords(5, WordStatus.NEW, 0);
        seedResultSession(words, false, Map.of(words.get(0).getId(), 1));

        ResultResponse result = executeResult(false);

        assertThat(result.getEarnedXp()).isEqualTo(75 + 25);
        assertThat(result.isPerfectBonus()).isFalse();
        assertThat(findRow(result, XpBreakdownType.GOOD_SESSION).amount()).isEqualTo(25);
        assertThat(findRowOptional(result, XpBreakdownType.PERFECT_SESSION)).isEmpty();
        assertThatBreakdownTypesInOrder(result,
                XpBreakdownType.NEW_WORDS, XpBreakdownType.GOOD_SESSION);
        assertThatBreakdownSumsToEarnedXp(result);
        assertThatUserXpIncreasedBy(100);
    }

    /**
     * Repeat, 5 LEARNING (rc=1), 0 промахов → advance.
     * Ожидаемо: 5 × 10 (reviewed) + 50 (perfect) = 100 XP. Все → LEARNED, rc=2.
     */
    @Test
    @DisplayName("REPEAT_PERFECT advance: 50 + 50 = 100 XP, все LEARNED rc=2")
    @Transactional
    void repeatPerfectAdvance() {
        setDailyGoal(5);
        List<Word> words = createWords(5, WordStatus.LEARNING, 1);
        seedResultSession(words, true, Map.of());

        ResultResponse result = executeResult(true);

        assertThat(result.getResultState()).isEqualTo(ResultState.REPEAT_PERFECT);
        assertThat(result.getEarnedXp()).isEqualTo(50 + 50);
        assertThat(result.isPerfectBonus()).isTrue();
        assertThat(result.getPerfectWordsCount()).isEqualTo(5);
        assertThat(findRow(result, XpBreakdownType.REVIEWED_WORDS).amount()).isEqualTo(50);
        assertThat(findRow(result, XpBreakdownType.REVIEWED_WORDS).count()).isNull();
        assertThat(findRowOptional(result, XpBreakdownType.WORD_MASTERED)).isEmpty();
        assertThat(findRowOptional(result, XpBreakdownType.DAILY_GOAL)).isEmpty();
        assertThatBreakdownSumsToEarnedXp(result);
        words.forEach(w -> {
            Word reloaded = reload(w);
            assertThat(reloaded.getStatus()).isEqualTo(WordStatus.LEARNED);
            assertThat(reloaded.getRepeatCount()).isEqualTo(2);
        });
        assertThatUserXpIncreasedBy(100);
    }

    /**
     * Repeat, 5 LEARNING (rc=8 → 9), 0 промахов → mastery всех.
     * Ожидаемо: 5 × 10 (reviewed) + 5 × 50 (mastery) + 50 (perfect) = 350 XP.
     */
    @Test
    @DisplayName("REPEAT mastery всех: 50 + 250 + 50 = 350 XP, все LEARNED rc=9")
    @Transactional
    void repeatMasteryAllCleanNinth() {
        List<Word> words = createWords(5, WordStatus.LEARNING, 8);
        seedResultSession(words, true, Map.of());

        ResultResponse result = executeResult(true);

        assertThat(result.getEarnedXp()).isEqualTo(50 + 250 + 50);
        XpBreakdownItem mastered = findRow(result, XpBreakdownType.WORD_MASTERED);
        assertThat(mastered.count()).isEqualTo(5);
        assertThat(mastered.unitAmount()).isEqualTo(50);
        assertThat(mastered.amount()).isEqualTo(250);
        assertThatBreakdownTypesInOrder(result,
                XpBreakdownType.REVIEWED_WORDS, XpBreakdownType.WORD_MASTERED, XpBreakdownType.PERFECT_SESSION);
        assertThatBreakdownSumsToEarnedXp(result);
        words.forEach(w -> assertThat(reload(w).getRepeatCount()).isEqualTo(9));
        assertThatUserXpIncreasedBy(350);
    }

    /**
     * Repeat, 5 LEARNING (rc=3), смешанные тиры: advance/hold/demote.
     * A(0)→adv rc4 LEARNED +10; B(1)→hold rc3 LEARNING +5; C(2)→demote rc2 LEARNING +0;
     * D(0)→adv rc4 LEARNED +10; E(1)→hold rc3 LEARNING +5.
     * reviewed_words = 20 (advance) + 10 (hold) = 30 XP. maxPerWord=2 → нет good. earnedXp=30.
     */
    @Test
    @DisplayName("REPEAT смешанные тиры: rc advance+1 / hold 0 / demote-1; earnedXp=30")
    @Transactional
    void repeatMixedTiersAdjustsRepeatCount() {
        List<Word> words = createWords(5, WordStatus.LEARNING, 3);
        Word a = words.get(0);
        Word b = words.get(1);
        Word c = words.get(2);
        Word d = words.get(3);
        Word e = words.get(4);
        Map<Long, Integer> mistakes = new HashMap<>();
        mistakes.put(b.getId(), 1);
        mistakes.put(c.getId(), 2);
        mistakes.put(e.getId(), 1);
        seedResultSession(words, true, mistakes);

        ResultResponse result = executeResult(true);

        assertThat(result.getResultState()).isEqualTo(ResultState.REPEAT_WITH_MISTAKES);
        assertThat(result.getEarnedXp()).isEqualTo(30);
        assertThat(findRow(result, XpBreakdownType.REVIEWED_WORDS).amount()).isEqualTo(30);
        assertThat(findRowOptional(result, XpBreakdownType.PERFECT_SESSION)).isEmpty();
        assertThat(findRowOptional(result, XpBreakdownType.GOOD_SESSION)).isEmpty();
        assertThat(result.getPerfectWordsCount()).isEqualTo(2);
        assertThat(result.getCleanWordsCount()).isEqualTo(2);
        assertThat(result.getAcceptableWordsCount()).isEqualTo(1);
        assertThatBreakdownSumsToEarnedXp(result);

        assertThat(reload(a).getRepeatCount()).isEqualTo(4);
        assertThat(reload(a).getStatus()).isEqualTo(WordStatus.LEARNED);
        assertThat(reload(b).getRepeatCount()).isEqualTo(3);
        assertThat(reload(b).getStatus()).isEqualTo(WordStatus.LEARNING);
        assertThat(reload(c).getRepeatCount()).isEqualTo(2);
        assertThat(reload(c).getStatus()).isEqualTo(WordStatus.LEARNING);
        assertThat(reload(d).getRepeatCount()).isEqualTo(4);
        assertThat(reload(e).getRepeatCount()).isEqualTo(3);
        assertThatUserXpIncreasedBy(30);
    }

    /**
     * Repeat, demote при rc=1 не уходит ниже 1.
     */
    @Test
    @DisplayName("REPEAT demote клампится до 1 при rc=1")
    @Transactional
    void repeatDemoteClampsAtOne() {
        List<Word> words = createWords(1, WordStatus.LEARNING, 1);
        seedResultSession(words, true, Map.of(words.get(0).getId(), 2));

        executeResult(true);

        assertThat(reload(words.get(0)).getRepeatCount()).isEqualTo(1);
        assertThat(reload(words.get(0)).getStatus()).isEqualTo(WordStatus.LEARNING);
    }

    private ResultResponse executeResult(boolean isRepeat) {
        ResponseEntity<?> response = studyService.getNextScreen(userDetails, isRepeat);
        assertThat(response.getBody()).isInstanceOf(ResultResponse.class);
        return (ResultResponse) response.getBody();
    }

    private Word reload(Word word) {
        return wordRepository.findById(word.getId()).orElseThrow();
    }

    private void assertThatUserXpIncreasedBy(long expected) {
        User reloaded = userRepository.findById(user.getId()).orElseThrow();
        assertThat(reloaded.getTotalXp()).isEqualTo(expected);

        LocalDate weekStart = currentWeekStart();
        Optional<Integer> weeklyXp = userWeeklyXpRepository.findXp(user.getId(), weekStart);
        assertThat(weeklyXp).contains((int) expected);
    }

    /**
     * Проверяет инвариант ТЗ: earnedXp == sum(xpBreakdown[].amount), все amount > 0.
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

    /**
     * Сеет RESULT-сессию в Redis: слова + промах-маркеры по числу промах-стадий на слово.
     *
     * @param words                 слова сессии
     * @param isRepeat              режим (true — repeat, false — study)
     * @param mistakeStagesByWordId число промах-стадий на каждое слово (отсутствующие → 0)
     */
    private void seedResultSession(List<Word> words, boolean isRepeat, Map<Long, Integer> mistakeStagesByWordId) {
        StudySession session = new StudySession();
        session.setUserId(user.getId());
        session.setStudyLanguage("en");
        session.setNativeLanguage("ru");
        session.setCurrentStage(ExerciseStage.RESULT);
        session.setRepeat(isRepeat);
        for (Word w : words) {
            StudyWord sw = new StudyWord();
            sw.setWordId(w.getId());
            sw.setWord(w.getStudyLangWord());
            sw.setTranslation(w.getUserLangWord());
            session.getStudyWords().add(sw);

            int stages = mistakeStagesByWordId.getOrDefault(w.getId(), 0);
            for (int s = 0; s < stages; s++) {
                session.getMistakeMarkers().add(new StudySession.MistakeMarker(w.getId(), CHECKING_STAGES[s]));
            }
        }
        studySessionService.save(session);
    }
}
