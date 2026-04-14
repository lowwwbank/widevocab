package com.betgroup.backend.service;

import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.exception_handling.UserDictionaryNotFoundException;
import com.betgroup.backend.repository.UserDictionaryRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис статистики словаря пользователя.
 * Управляет счётчиками изученных слов, дневным прогрессом и общей статистикой.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserDictionaryStatsService {
    private final UserDictionaryRepository userDictionaryRepository;

    /**
     * Находит словарь пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return словарь пользователя
     * @throws UserDictionaryNotFoundException если словарь не найден
     */
    public UserDictionary findById(long id) {
        return userDictionaryRepository.findById(id).orElseThrow(UserDictionaryNotFoundException::new);
    }

    /**
     * Возвращает статус изучения слов для пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return статистика изучения
     */
    public ResponseEntity<StudyStatus> getStudyStatus(CustomUserDetails userDetails) {
        UserDictionary userDictionary = findById(userDetails.getUserId());

        StudyStatus studyStatus = new StudyStatus(
                userDictionary.getDailyWordGoal(),
                userDictionary.getLearnedWordsToday(),
                userDictionary.getTotalLearned(),
                (int)userDictionary.getAveragePacePerDay(),
                userDictionary.getTotalInDictionary()
        );

        log.debug("Статус изучения для пользователя id: {}: выучено сегодня {}, всего {}", userDetails.getUserId(), studyStatus.getLearnedWordsToday(), studyStatus.getTotalLearned());
        return ResponseEntity.ok(studyStatus);
    }

    /**
     * Увеличивает счётчик слов в словаре пользователя на единицу.
     *
     * @param userId идентификатор пользователя
     */
    @Transactional
    public void addNewWord(Long userId){
        UserDictionary userDictionary = userDictionaryRepository.findById(userId).orElseThrow(UserDictionaryNotFoundException::new);

        int totalInDictionary = userDictionary.getTotalInDictionary();

        userDictionary.setTotalInDictionary(totalInDictionary + 1);
        userDictionaryRepository.save(userDictionary);
        log.info("Добавлено новое слово в словарь пользователя id: {}, всего: {}", userId, totalInDictionary + 1);
    }

    /**
     * Фиксирует изучение слова: увеличивает счётчики и пересчитывает средний темп.
     *
     * @param userId идентификатор пользователя
     */
    @Transactional
    public void learnWord(Long userId) {
        UserDictionary userDictionary = userDictionaryRepository.findById(userId).orElseThrow(UserDictionaryNotFoundException::new);

        int totalLearned = userDictionary.getTotalLearned();
        int learnedWordsToday = userDictionary.getLearnedWordsToday();
        double averagePacePerDay = userDictionary.getAveragePacePerDay();

        if (learnedWordsToday == 0){
            userDictionary.setLearningDays(userDictionary.getLearningDays() + 1);
        }

        userDictionary.setTotalLearned(totalLearned + 1);
        userDictionary.setLearnedWordsToday(learnedWordsToday + 1);
        userDictionary.setAveragePacePerDay((averagePacePerDay * userDictionary.getLearningDays() + 1) / userDictionary.getLearningDays());

        userDictionaryRepository.save(userDictionary);
        log.info("Слово выучено пользователем id: {}, всего выучено: {}", userId, totalLearned + 1);
    }

    /**
     * Уменьшает счётчики словаря при удалении слова.
     *
     * @param userId     идентификатор пользователя
     * @param wordStatus статус удаляемого слова (для корректировки счётчика изученных)
     */
    @Transactional
    public void removeWord(Long userId, WordStatus wordStatus) {
        UserDictionary userDictionary = userDictionaryRepository.findById(userId).orElseThrow(UserDictionaryNotFoundException::new);

        int totalLearned = userDictionary.getTotalLearned();
        int totalInDictionary = userDictionary.getTotalInDictionary();

        userDictionary.setTotalInDictionary(Math.max(0, totalInDictionary - 1));

        if (wordStatus != WordStatus.NEW) {
            userDictionary.setTotalLearned(Math.max(0, totalLearned - 1));
        }

        userDictionaryRepository.save(userDictionary);
        log.info("Слово удалено из словаря пользователя id: {}, статус: {}", userId, wordStatus);
    }
}
