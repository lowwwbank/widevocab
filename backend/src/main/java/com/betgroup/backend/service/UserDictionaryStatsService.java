package com.betgroup.backend.service;

import com.betgroup.backend.cofig.LeaderboardXpProperties;
import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.UserDictionaryRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Сервис статистики словаря пользователя в разрезе языковой пары.
 * Счётчики по словам выводятся из dictionary_words, дневной счётчик сбрасывается лениво по last_reset_date.
 */
@Service
@Slf4j
public class UserDictionaryStatsService {
    private static final int DEFAULT_DAILY_GOAL = 5;

    private final UserDictionaryRepository userDictionaryRepository;
    private final WordRepository wordRepository;
    private final LeaderboardService leaderboardService;
    private final LeaderboardXpProperties xpProperties;
    private final Clock clock;

    public UserDictionaryStatsService(UserDictionaryRepository userDictionaryRepository,
                                      WordRepository wordRepository,
                                      LeaderboardService leaderboardService,
                                      LeaderboardXpProperties xpProperties,
                                      Clock clock) {
        this.userDictionaryRepository = userDictionaryRepository;
        this.wordRepository = wordRepository;
        this.leaderboardService = leaderboardService;
        this.xpProperties = xpProperties;
        this.clock = clock;
    }

    /**
     * Возвращает статус изучения слов для текущей языковой пары пользователя.
     * Ленивое создание записи при первом обращении. Lazy reset дневного счётчика.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return статистика изучения
     */
    @Transactional
    public ResponseEntity<StudyStatus> getStudyStatus(CustomUserDetails userDetails) {
        Long userId = userDetails.getUserId();
        String studyLang = userDetails.getStudyLanguage();
        String nativeLang = userDetails.getNativeLanguage();

        UserDictionary dict = getOrCreate(userId, studyLang, nativeLang);
        resetDailyCounterIfStale(dict);

        int totalInDictionary = (int) wordRepository.countByLanguagePair(userId, studyLang, nativeLang);
        int totalLearned = (int) wordRepository.countLearnedByLanguagePair(userId, studyLang, nativeLang);
        int wordsToRepeat = (int) wordRepository.countByLanguagePairAndStatus(userId, studyLang, nativeLang, WordStatus.LEARNING);

        StudyStatus status = new StudyStatus(
                dict.getDailyWordGoal(),
                dict.getLearnedWordsToday(),
                totalLearned,
                (int) dict.getAveragePacePerDay(),
                totalInDictionary,
                wordsToRepeat
        );

        log.debug("Статус изучения для пользователя id: {} пара {}/{}: выучено сегодня {}, в словаре {}, выучено {}, на повторении {}",
                userId, studyLang, nativeLang, status.getLearnedWordsToday(), totalInDictionary, totalLearned, wordsToRepeat);
        return ResponseEntity.ok(status);
    }

    /**
     * Фиксирует изучение слова в рамках языковой пары: сбрасывает дневной счётчик при смене дня,
     * инкрементирует learnedWordsToday, на первом слове дня увеличивает learningDays,
     * пересчитывает averagePacePerDay. Возвращает сумму XP, начисленного за закрытие
     * дневного плана в рамках этого вызова (0 или dailyGoal). Используется вызывающей
     * стороной для агрегации полного earnedXp сессии в ResultResponse.
     *
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return XP, фактически начисленный за закрытие дневного плана (0, если план не закрыт
     *         / уже был закрыт сегодня / начисление упало)
     */
    @Transactional
    public int learnWord(Long userId, String studyLanguage, String nativeLanguage) {
        UserDictionary dict = getOrCreate(userId, studyLanguage, nativeLanguage);
        resetDailyCounterIfStale(dict);

        if (dict.getLearnedWordsToday() == 0) {
            dict.setLearningDays(dict.getLearningDays() + 1);
        }

        dict.setLearnedWordsToday(dict.getLearnedWordsToday() + 1);

        int learningDays = dict.getLearningDays();
        if (learningDays > 0) {
            dict.setAveragePacePerDay((dict.getAveragePacePerDay() * learningDays + 1) / learningDays);
        }

        int dailyGoalXp = awardDailyGoalXpIfMet(userId, dict);

        userDictionaryRepository.save(dict);
        log.info("Слово выучено пользователем id: {} пара {}/{}, выучено сегодня: {}",
                userId, studyLanguage, nativeLanguage, dict.getLearnedWordsToday());
        return dailyGoalXp;
    }

    /**
     * Начисляет +dailyGoal XP при первом закрытии дневного плана за сегодня.
     * Идемпотентно по (user_id, study_language, native_language): после начисления
     * проставляется goal_met_date = сегодня, повторный вызов за тот же день no-op.
     *
     * @return фактически начисленный XP (0 при пропуске / ошибке)
     */
    private int awardDailyGoalXpIfMet(Long userId, UserDictionary dict) {
        LocalDate today = LocalDate.now(clock);
        boolean goalReached = dict.getLearnedWordsToday() >= dict.getDailyWordGoal();
        boolean alreadyAwarded = today.equals(dict.getGoalMetDate());
        if (!goalReached || alreadyAwarded) {
            return 0;
        }
        dict.setGoalMetDate(today);
        try {
            int awarded = leaderboardService.recordXp(userId, xpProperties.getDailyGoal());
            log.info("Дневной план закрыт: userId={} пара {}/{} +{} XP",
                    userId, dict.getStudyLanguage(), dict.getNativeLanguage(), awarded);
            return awarded;
        } catch (Exception e) {
            log.warn("XP за дневной план не начислен userId={} пара {}/{}",
                    userId, dict.getStudyLanguage(), dict.getNativeLanguage(), e);
            return 0;
        }
    }

    private UserDictionary getOrCreate(Long userId, String studyLanguage, String nativeLanguage) {
        return userDictionaryRepository
                .findByUserIdAndStudyLanguageAndNativeLanguage(userId, studyLanguage, nativeLanguage)
                .orElseGet(() -> createNew(userId, studyLanguage, nativeLanguage));
    }

    private UserDictionary createNew(Long userId, String studyLanguage, String nativeLanguage) {
        UserDictionary dict = new UserDictionary();
        dict.setUserId(userId);
        dict.setStudyLanguage(studyLanguage);
        dict.setNativeLanguage(nativeLanguage);
        dict.setDailyWordGoal(DEFAULT_DAILY_GOAL);
        dict.setLearnedWordsToday(0);
        dict.setLearningDays(0);
        dict.setAveragePacePerDay(0);
        dict.setLastResetDate(LocalDate.now(clock));
        UserDictionary saved = userDictionaryRepository.save(dict);
        log.info("Создана запись статистики для пользователя id: {} пара {}/{}", userId, studyLanguage, nativeLanguage);
        return saved;
    }

    private void resetDailyCounterIfStale(UserDictionary dict) {
        LocalDate today = LocalDate.now(clock);
        LocalDate lastReset = dict.getLastResetDate();
        if (today.equals(lastReset)) {
            return;
        }
        dict.setLearnedWordsToday(0);
        dict.setLastResetDate(today);
        userDictionaryRepository.save(dict);
    }
}
