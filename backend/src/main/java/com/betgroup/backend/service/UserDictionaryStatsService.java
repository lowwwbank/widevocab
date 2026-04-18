package com.betgroup.backend.service;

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
 * Stateful-счётчики (дневной прогресс, количество дней обучения, средний темп)
 * хранятся в user_dictionaries per (user_id, study_language, native_language).
 * Количество слов в словаре, количество выученных и количество готовых к повторению
 * выводятся из dictionary_words на лету. Дневной счётчик сбрасывается лениво
 * при первом обращении в новый день по last_reset_date.
 */
@Service
@Slf4j
public class UserDictionaryStatsService {
    private static final int DEFAULT_DAILY_GOAL = 5;

    private final UserDictionaryRepository userDictionaryRepository;
    private final WordRepository wordRepository;
    private final Clock clock;

    public UserDictionaryStatsService(UserDictionaryRepository userDictionaryRepository,
                                      WordRepository wordRepository,
                                      Clock clock) {
        this.userDictionaryRepository = userDictionaryRepository;
        this.wordRepository = wordRepository;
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
        int totalLearned = (int) wordRepository.countByLanguagePairAndStatus(userId, studyLang, nativeLang, WordStatus.LEARNED);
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
     * пересчитывает averagePacePerDay.
     *
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     */
    @Transactional
    public void learnWord(Long userId, String studyLanguage, String nativeLanguage) {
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

        userDictionaryRepository.save(dict);
        log.info("Слово выучено пользователем id: {} пара {}/{}, выучено сегодня: {}",
                userId, studyLanguage, nativeLanguage, dict.getLearnedWordsToday());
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
