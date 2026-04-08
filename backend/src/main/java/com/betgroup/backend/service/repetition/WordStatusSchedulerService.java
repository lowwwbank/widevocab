package com.betgroup.backend.service.repetition;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Сервис-шедулер для периодического обновления статусов слов.
 * Раз в 12 часов проверяет слова со статусом LEARNED и переводит
 * готовые к повторению в статус LEARNING. Обрабатывает слова
 * пакетами для экономии памяти.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WordStatusSchedulerService {

    private static final int BATCH_SIZE = 500;

    private final WordRepository wordRepository;
    private final RepetitionStrategy repetitionStrategy;

    /**
     * Обновляет статусы слов на основе стратегии интервального повторения.
     * Слова со статусом LEARNED, для которых наступил интервал повторения,
     * переводятся в LEARNING. Полностью выученные слова не затрагиваются.
     * Обработка идёт постранично по {@value BATCH_SIZE} слов.
     */
    @Scheduled(fixedRate = 12, timeUnit = TimeUnit.HOURS)
    public void updateWordStatuses() {
        log.info("Запуск обновления статусов слов");

        int totalUpdated = 0;
        int page = 0;
        Page<Word> wordPage;

        do {
            wordPage = wordRepository.findAllByStatus(WordStatus.LEARNED, PageRequest.of(page, BATCH_SIZE));
            List<Word> wordsToUpdate = new ArrayList<>();

            for (Word word : wordPage.getContent()) {
                if (repetitionStrategy.isFullyLearned(word)) {
                    continue;
                }

                if (repetitionStrategy.isReadyForReview(word)) {
                    word.setStatus(WordStatus.LEARNING);
                    wordsToUpdate.add(word);
                }
            }

            if (!wordsToUpdate.isEmpty()) {
                wordRepository.saveAll(wordsToUpdate);
                totalUpdated += wordsToUpdate.size();
            }

            page++;
        } while (wordPage.hasNext());

        log.info("Обновление статусов завершено: {} слов переведено в LEARNING", totalUpdated);
    }
}
