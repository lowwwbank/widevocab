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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link WordStatusSchedulerService}.
 * Проверяют логику периодического обновления статусов слов с пагинацией.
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
            Page<Word> page = new PageImpl<>(List.of(word), PageRequest.of(0, 500), 1);

            when(wordRepository.findAllByStatus(eq(WordStatus.LEARNED), any(PageRequest.class))).thenReturn(page);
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
            Page<Word> page = new PageImpl<>(List.of(word), PageRequest.of(0, 500), 1);

            when(wordRepository.findAllByStatus(eq(WordStatus.LEARNED), any(PageRequest.class))).thenReturn(page);
            when(repetitionStrategy.isFullyLearned(word)).thenReturn(true);

            schedulerService.updateWordStatuses();

            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNED);
            verify(wordRepository, never()).saveAll(argThat(words -> !((List<?>) words).isEmpty()));
        }

        /**
         * Проверяет, что слово, для которого ещё не наступил интервал повторения,
         * не меняет статус.
         */
        @Test
        @DisplayName("интервал повторения ещё не наступил — статус не меняется")
        void wordNotReadyForReviewNotChanged() {
            Word word = createWord(1L, WordStatus.LEARNED, 2, Instant.now().minus(1, ChronoUnit.HOURS));
            Page<Word> page = new PageImpl<>(List.of(word), PageRequest.of(0, 500), 1);

            when(wordRepository.findAllByStatus(eq(WordStatus.LEARNED), any(PageRequest.class))).thenReturn(page);
            when(repetitionStrategy.isFullyLearned(word)).thenReturn(false);
            when(repetitionStrategy.isReadyForReview(word)).thenReturn(false);

            schedulerService.updateWordStatuses();

            assertThat(word.getStatus()).isEqualTo(WordStatus.LEARNED);
            verify(wordRepository, never()).saveAll(argThat(words -> !((List<?>) words).isEmpty()));
        }

        /**
         * Проверяет, что при пустой странице saveAll не вызывается
         * и не происходит ошибок.
         */
        @Test
        @DisplayName("нет слов со статусом LEARNED — saveAll не вызывается")
        void noLearnedWordsNoSaveAll() {
            Page<Word> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 500), 0);

            when(wordRepository.findAllByStatus(eq(WordStatus.LEARNED), any(PageRequest.class))).thenReturn(emptyPage);

            schedulerService.updateWordStatuses();

            verify(wordRepository, never()).saveAll(any());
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

            Page<Word> page = new PageImpl<>(List.of(readyWord, notReadyWord, fullyLearnedWord), PageRequest.of(0, 500), 3);

            when(wordRepository.findAllByStatus(eq(WordStatus.LEARNED), any(PageRequest.class))).thenReturn(page);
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

        /**
         * Проверяет, что при нескольких страницах каждая обрабатывается отдельно.
         * totalElements = 1000 чтобы hasNext() вернул true для первой страницы.
         */
        @Test
        @DisplayName("две страницы — обе обрабатываются")
        void multiplePagesProcessed() {
            Word word1 = createWord(1L, WordStatus.LEARNED, 1, Instant.now().minus(2, ChronoUnit.DAYS));
            Word word2 = createWord(2L, WordStatus.LEARNED, 2, Instant.now().minus(4, ChronoUnit.DAYS));

            Page<Word> firstPage = new PageImpl<>(List.of(word1), PageRequest.of(0, 500), 1000);
            Page<Word> secondPage = new PageImpl<>(List.of(word2), PageRequest.of(1, 500), 1000);

            when(wordRepository.findAllByStatus(eq(WordStatus.LEARNED), eq(PageRequest.of(0, 500)))).thenReturn(firstPage);
            when(wordRepository.findAllByStatus(eq(WordStatus.LEARNED), eq(PageRequest.of(1, 500)))).thenReturn(secondPage);
            when(repetitionStrategy.isFullyLearned(any())).thenReturn(false);
            when(repetitionStrategy.isReadyForReview(word1)).thenReturn(true);
            when(repetitionStrategy.isReadyForReview(word2)).thenReturn(true);

            schedulerService.updateWordStatuses();

            assertThat(word1.getStatus()).isEqualTo(WordStatus.LEARNING);
            assertThat(word2.getStatus()).isEqualTo(WordStatus.LEARNING);
            verify(wordRepository, times(2)).saveAll(any());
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
