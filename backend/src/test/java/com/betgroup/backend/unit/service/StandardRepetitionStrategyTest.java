package com.betgroup.backend.unit.service;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.service.repetition.RepetitionAlgorithm;
import com.betgroup.backend.service.repetition.StandardRepetitionStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Юнит-тесты для {@link StandardRepetitionStrategy}.
 * Проверяют логику определения готовности слова к повторению
 * и завершённости изучения по алгоритму 1-3-7-14-30-60-120-365.
 */
@DisplayName("StandardRepetitionStrategy: юнит-тесты")
class StandardRepetitionStrategyTest {

    private StandardRepetitionStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new StandardRepetitionStrategy();
    }

    @Nested
    @DisplayName("getAlgorithm")
    class GetAlgorithm {

        /**
         * Проверяет, что стратегия возвращает корректный идентификатор алгоритма.
         */
        @Test
        @DisplayName("возвращает STANDARD_1_3_7_14")
        void returnsStandardAlgorithm() {
            assertThat(strategy.getAlgorithm()).isEqualTo(RepetitionAlgorithm.STANDARD_1_3_7_14);
        }
    }

    @Nested
    @DisplayName("isReadyForReview")
    class IsReadyForReview {

        /**
         * Проверяет, что слово с repeatCount=1 готово к повторению
         * спустя 1 день после последней тренировки.
         */
        @Test
        @DisplayName("repeatCount=1, прошёл 1 день — готово к повторению")
        void repeatCount1OneDayPassed() {
            Word word = createWord(WordStatus.LEARNED, 1, Instant.now().minus(25, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount=1 НЕ готово к повторению,
         * если прошло менее 1 дня.
         */
        @Test
        @DisplayName("repeatCount=1, прошло менее 1 дня — не готово")
        void repeatCount1LessThanOneDayPassed() {
            Word word = createWord(WordStatus.LEARNED, 1, Instant.now().minus(12, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isFalse();
        }

        /**
         * Проверяет, что слово с repeatCount=2 готово к повторению
         * спустя 3 дня.
         */
        @Test
        @DisplayName("repeatCount=2, прошло 3 дня — готово к повторению")
        void repeatCount2ThreeDaysPassed() {
            Word word = createWord(WordStatus.LEARNED, 2, Instant.now().minus(3, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount=2 НЕ готово,
         * если прошло менее 3 дней.
         */
        @Test
        @DisplayName("repeatCount=2, прошло 2 дня — не готово")
        void repeatCount2TwoDaysPassed() {
            Word word = createWord(WordStatus.LEARNED, 2, Instant.now().minus(2, ChronoUnit.DAYS));

            assertThat(strategy.isReadyForReview(word)).isFalse();
        }

        /**
         * Проверяет, что слово с repeatCount=3 готово спустя 7 дней.
         */
        @Test
        @DisplayName("repeatCount=3, прошло 7 дней — готово к повторению")
        void repeatCount3SevenDaysPassed() {
            Word word = createWord(WordStatus.LEARNED, 3, Instant.now().minus(7, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount=4 готово спустя 14 дней.
         */
        @Test
        @DisplayName("repeatCount=4, прошло 14 дней — готово к повторению")
        void repeatCount4FourteenDaysPassed() {
            Word word = createWord(WordStatus.LEARNED, 4, Instant.now().minus(14, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount=5 готово спустя 30 дней.
         */
        @Test
        @DisplayName("repeatCount=5, прошло 30 дней — готово к повторению")
        void repeatCount5ThirtyDaysPassed() {
            Word word = createWord(WordStatus.LEARNED, 5, Instant.now().minus(30, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount=6 готово спустя 60 дней.
         */
        @Test
        @DisplayName("repeatCount=6, прошло 60 дней — готово к повторению")
        void repeatCount6SixtyDaysPassed() {
            Word word = createWord(WordStatus.LEARNED, 6, Instant.now().minus(60, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount=7 готово спустя 120 дней.
         */
        @Test
        @DisplayName("repeatCount=7, прошло 120 дней — готово к повторению")
        void repeatCount7OneHundredTwentyDaysPassed() {
            Word word = createWord(WordStatus.LEARNED, 7, Instant.now().minus(120, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount=8 готово спустя 365 дней.
         */
        @Test
        @DisplayName("repeatCount=8, прошло 365 дней — готово к повторению")
        void repeatCount8OneYearPassed() {
            Word word = createWord(WordStatus.LEARNED, 8, Instant.now().minus(365, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));

            assertThat(strategy.isReadyForReview(word)).isTrue();
        }

        /**
         * Проверяет, что полностью выученное слово (repeatCount >= 9)
         * никогда не готово к повторению.
         */
        @Test
        @DisplayName("repeatCount=9 (полностью выучено) — не готово к повторению")
        void fullyLearnedWordNotReadyForReview() {
            Word word = createWord(WordStatus.LEARNED, 9, Instant.now().minus(1000, ChronoUnit.DAYS));

            assertThat(strategy.isReadyForReview(word)).isFalse();
        }

        /**
         * Проверяет, что слово с repeatCount=0 (ни разу не повторялось)
         * не готово к повторению.
         */
        @Test
        @DisplayName("repeatCount=0 — не готово к повторению")
        void repeatCountZeroNotReady() {
            Word word = createWord(WordStatus.LEARNED, 0, Instant.now().minus(100, ChronoUnit.DAYS));

            assertThat(strategy.isReadyForReview(word)).isFalse();
        }

        /**
         * Проверяет, что слово без lastTraining не готово к повторению.
         */
        @Test
        @DisplayName("lastTraining = null — не готово к повторению")
        void nullLastTrainingNotReady() {
            Word word = createWord(WordStatus.LEARNED, 1, null);

            assertThat(strategy.isReadyForReview(word)).isFalse();
        }
    }

    @Nested
    @DisplayName("isFullyLearned")
    class IsFullyLearned {

        /**
         * Проверяет, что слово с repeatCount меньше 9 ещё не выучено.
         */
        @Test
        @DisplayName("repeatCount=8 — ещё не выучено полностью")
        void repeatCount8NotFullyLearned() {
            Word word = createWord(WordStatus.LEARNED, 8, Instant.now());

            assertThat(strategy.isFullyLearned(word)).isFalse();
        }

        /**
         * Проверяет, что слово с repeatCount=9 (8 интервалов + первое изучение)
         * считается полностью выученным.
         */
        @Test
        @DisplayName("repeatCount=9 — полностью выучено")
        void repeatCount9FullyLearned() {
            Word word = createWord(WordStatus.LEARNED, 9, Instant.now());

            assertThat(strategy.isFullyLearned(word)).isTrue();
        }

        /**
         * Проверяет, что слово с repeatCount > 9 тоже считается выученным.
         */
        @Test
        @DisplayName("repeatCount=12 — полностью выучено")
        void repeatCount12FullyLearned() {
            Word word = createWord(WordStatus.LEARNED, 12, Instant.now());

            assertThat(strategy.isFullyLearned(word)).isTrue();
        }
    }

    private Word createWord(WordStatus status, int repeatCount, Instant lastTraining) {
        Word word = new Word();
        word.setId(1L);
        word.setUserId(1L);
        word.setStudyLangWord("test");
        word.setUserLangWord("тест");
        word.setStatus(status);
        word.setRepeatCount(repeatCount);
        word.setLastTraining(lastTraining);
        word.setCreatedAt(Instant.now());
        return word;
    }
}
