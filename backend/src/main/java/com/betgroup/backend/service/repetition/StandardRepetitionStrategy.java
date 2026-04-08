package com.betgroup.backend.service.repetition;

import com.betgroup.backend.entities.Word;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Стандартная стратегия интервального повторения с фиксированными интервалами.
 * Интервалы: 1, 3, 7, 14, 30, 60, 120, 365 дней.
 * После 8 успешных повторений (repeatCount = 9, включая первое изучение)
 * слово считается полностью выученным.
 */
@Component
public class StandardRepetitionStrategy implements RepetitionStrategy {

    private static final List<Integer> INTERVALS_DAYS = List.of(1, 3, 7, 14, 30, 60, 120, 365);

    /** {@inheritDoc} */
    @Override
    public RepetitionAlgorithm getAlgorithm() {
        return RepetitionAlgorithm.STANDARD_1_3_7_14;
    }

    /**
     * {@inheritDoc}
     * <p>Слово готово к повторению, если:
     * <ul>
     *   <li>lastTraining не null</li>
     *   <li>repeatCount от 1 до 8 (включительно)</li>
     *   <li>с момента lastTraining прошло не менее intervals[repeatCount - 1] дней</li>
     * </ul>
     */
    @Override
    public boolean isReadyForReview(Word word) {
        if (word.getLastTraining() == null) {
            return false;
        }

        int repeatCount = word.getRepeatCount();
        if (repeatCount < 1 || repeatCount > INTERVALS_DAYS.size()) {
            return false;
        }

        int intervalDays = INTERVALS_DAYS.get(repeatCount - 1);
        Instant nextReviewDate = word.getLastTraining().plus(intervalDays, ChronoUnit.DAYS);
        return !Instant.now().isBefore(nextReviewDate);
    }

    /**
     * {@inheritDoc}
     * <p>Слово выучено, если repeatCount >= 9 (первое изучение + 8 повторений).
     */
    @Override
    public boolean isFullyLearned(Word word) {
        return word.getRepeatCount() >= INTERVALS_DAYS.size() + 1;
    }
}
