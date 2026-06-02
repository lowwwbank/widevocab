package com.betgroup.backend.unit.dto;

import com.betgroup.backend.dtos.study.WordTier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Юнит-тесты {@link WordTier} — единого источника правды для маппинга
 * «число промах-стадий → тир качества слова».
 */
@DisplayName("WordTier: маппинг числа промах-стадий в тир")
class WordTierTest {

    @ParameterizedTest(name = "{0} промах-стадий → {1}")
    @CsvSource({
            "0, PERFECT",
            "1, CLEAN",
            "2, ACCEPTABLE",
            "3, DIRTY",
            "4, DIRTY",
            "10, DIRTY"
    })
    @DisplayName("from(mistakeStages) возвращает корректный тир")
    void fromMapsMistakeStagesToTier(int mistakeStages, WordTier expected) {
        assertThat(WordTier.from(mistakeStages)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "негативный вход {0} → PERFECT (защитная нормализация)")
    @CsvSource({"-1", "-5"})
    @DisplayName("from с отрицательным входом не падает и даёт PERFECT")
    void fromTreatsNegativeAsPerfect(int mistakeStages) {
        assertThat(WordTier.from(mistakeStages)).isEqualTo(WordTier.PERFECT);
    }
}
