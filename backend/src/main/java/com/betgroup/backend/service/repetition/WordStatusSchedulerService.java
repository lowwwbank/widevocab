package com.betgroup.backend.service.repetition;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Сервис-шедулер для периодического обновления статусов слов.
 * Раз в 12 часов проверяет слова со статусом LEARNED и переводит
 * готовые к повторению в статус LEARNING.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WordStatusSchedulerService {

    private final WordRepository wordRepository;
    private final RepetitionStrategy repetitionStrategy;

    /**
     * Обновляет статусы слов на основе стратегии интервального повторения.
     * Слова со статусом LEARNED, для которых наступил интервал повторения,
     * переводятся в LEARNING. Полностью выученные слова не затрагиваются.
     */
    @Scheduled(fixedRate = 12, timeUnit = TimeUnit.HOURS)
    public void updateWordStatuses() {
        log.info("Запуск обновления статусов слов");

        List<Word> learnedWords = wordRepository.findAllByStatus(WordStatus.LEARNED);
        List<Word> wordsToUpdate = new ArrayList<>();

        for (Word word : learnedWords) {
            if (repetitionStrategy.isFullyLearned(word)) {
                continue;
            }

            if (repetitionStrategy.isReadyForReview(word)) {
                word.setStatus(WordStatus.LEARNING);
                wordsToUpdate.add(word);
            }
        }

        wordRepository.saveAll(wordsToUpdate);
        log.info("Обновление статусов завершено: {} слов переведено в LEARNING", wordsToUpdate.size());
    }
}
