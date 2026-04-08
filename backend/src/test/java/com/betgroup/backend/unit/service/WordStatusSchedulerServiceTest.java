package com.betgroup.backend.unit.service;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.service.repetition.RepetitionStrategy;
import com.betgroup.backend.service.repetition.WordStatusSchedulerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link WordStatusSchedulerService}.
 * Проверяют логику периодического обновления статусов слов.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WordStatusSchedulerService: юнит-тесты")
class WordStatusSchedulerServiceTest {

    @Mock
    private WordRepository wordRepository;

    @Mock
    private RepetitionStrategy repetitionStrategy;

    @InjectMocks
    private WordStatusSchedulerService schedulerService;

    @Nested
    @DisplayName("updateWordStatuses")
    class UpdateWordStatuses {

        /**
         * Проверяет, что слово со статусом LEARNED, готовое к повторению
         * и ещё не выученное полностью, переводится в LEARNING.
         */
        @Test
        @DisplayName("слово готово к повторению и не выучено полностью — переводится в LEARNING")
        void wordReadyForReviewChangedToLearning() {
            Word word = createWord(1L, WordStatus.LEARNED, 2, Instant.now().minus(4, ChronoUnit.DAYS));

            when(wordRepository.findAllByStatus(WordStatus.LEARNED)).thenReturn(List.of(word));
            when(repetitionStrategy.isFullyLearned(word)).thenReturn(false);
            when(repetitionStrategy.isReadyForReview(word)).thenReturn(true);

            schedulerService.updateWordStatuses();

            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNING);
            verify(wordRepository).saveAll(List.of(word));
        }

        /**
         * Проверяет, что полностью выученное слово не меняет статус.
         */
        @Test
        @DisplayName("слово полностью выучено — статус не меняется")
        void fullyLearnedWordNotChanged() {
            Word word = createWord(1L, WordStatus.LEARNED, 9, Instant.now().minus(400, ChronoUnit.DAYS));

            when(wordRepository.findAllByStatus(WordStatus.LEARNED)).thenReturn(List.of(word));
            when(repetitionStrategy.isFullyLearned(word)).thenReturn(true);

            schedulerService.updateWordStatuses();

            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNED);
            verify(wordRepository).saveAll(Collections.emptyList());
        }

        /**
         * Проверяет, что слово, для которого ещё не наступил интервал повторения,
         * не меняет статус.
         */
        @Test
        @DisplayName("интервал повторения ещё не наступил — статус не меняется")
        void wordNotReadyForReviewNotChanged() {
            Word word = createWord(1L, WordStatus.LEARNED, 2, Instant.now().minus(1, ChronoUnit.HOURS));

            when(wordRepository.findAllByStatus(WordStatus.LEARNED)).thenReturn(List.of(word));
            when(repetitionStrategy.isFullyLearned(word)).thenReturn(false);
            when(repetitionStrategy.isReadyForReview(word)).thenReturn(false);

            schedulerService.updateWordStatuses();

            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNED);
            verify(wordRepository).saveAll(Collections.emptyList());
        }

        /**
         * Проверяет, что при пустом списке слов saveAll вызывается с пустым списком
         * и не происходит ошибок.
         */
        @Test
        @DisplayName("нет слов со статусом LEARNED — saveAll вызывается с пустым списком")
        void noLearnedWordsEmptySaveAll() {
            when(wordRepository.findAllByStatus(WordStatus.LEARNED)).thenReturn(Collections.emptyList());

            schedulerService.updateWordStatuses();

            verify(wordRepository).saveAll(Collections.emptyList());
        }

        /**
         * Проверяет, что из нескольких слов обновляются только те, которые готовы к повторению.
         */
        @Test
        @DisplayName("несколько слов — обновляются только готовые к повторению")
        void multipleWordsOnlyReadyOnesUpdated() {
            Word readyWord = createWord(1L, WordStatus.LEARNED, 2, Instant.now().minus(4, ChronoUnit.DAYS));
            Word notReadyWord = createWord(2L, WordStatus.LEARNED, 1, Instant.now().minus(6, ChronoUnit.HOURS));
            Word fullyLearnedWord = createWord(3L, WordStatus.LEARNED, 9, Instant.now().minus(400, ChronoUnit.DAYS));

            when(wordRepository.findAllByStatus(WordStatus.LEARNED)).thenReturn(List.of(readyWord, notReadyWord, fullyLearnedWord));
            when(repetitionStrategy.isFullyLearned(readyWord)).thenReturn(false);
            when(repetitionStrategy.isFullyLearned(notReadyWord)).thenReturn(false);
            when(repetitionStrategy.isFullyLearned(fullyLearnedWord)).thenReturn(true);
            when(repetitionStrategy.isReadyForReview(readyWord)).thenReturn(true);
            when(repetitionStrategy.isReadyForReview(notReadyWord)).thenReturn(false);

            schedulerService.updateWordStatuses();

            assertThat(readyWord.getStatus()).isEqualTo(WordStatus.LEARNING);
            assertThat(notReadyWord.getStatus()).isEqualTo(WordStatus.LEARNED);
            assertThat(fullyLearnedWord.getStatus()).isEqualTo(WordStatus.LEARNED);
            verify(wordRepository).saveAll(List.of(readyWord));
        }
    }

    private Word createWord(Long id, WordStatus status, int repeatCount, Instant lastTraining) {
        Word word = new Word();
        word.setId(id);
        word.setUserId(1L);
        word.setStudyLangWord("word" + id);
        word.setUserLangWord("слово" + id);
        word.setStatus(status);
        word.setRepeatCount(repeatCount);
        word.setLastTraining(lastTraining);
        word.setCreatedAt(Instant.now());
        return word;
    }
}
