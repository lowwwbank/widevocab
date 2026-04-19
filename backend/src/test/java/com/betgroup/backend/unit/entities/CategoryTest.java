package com.betgroup.backend.unit.entities;

import com.betgroup.backend.entities.Category;
import com.betgroup.backend.exception_handling.UnsupportedCategoryException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Юнит-тесты для {@link Category}.
 * Проверяют регистронезависимый парсинг из строки, сериализацию через {@code value}
 * и выбрасывание {@link UnsupportedCategoryException} на невалидных значениях.
 */
@DisplayName("Category: юнит-тесты enum")
class CategoryTest {

    /**
     * Проверяет: {@code getValue()} возвращает ожидаемое Capitalized-значение для всех категорий.
     */
    @ParameterizedTest
    @EnumSource(Category.class)
    @DisplayName("getValue() — Capitalized формат для всех констант")
    void getValueReturnsCapitalizedForAll(Category category) {
        String value = category.getValue();
        assertThat(value).isNotBlank();
        assertThat(value).matches("[A-Z][a-z]+");
        assertThat(value.equalsIgnoreCase(category.name())).isTrue();
    }

    /**
     * Проверяет: регистронезависимый парсинг по value и по name для всех 8 категорий.
     */
    @ParameterizedTest
    @CsvSource({
            "Travel,     TRAVEL",
            "travel,     TRAVEL",
            "TRAVEL,     TRAVEL",
            "tRaVeL,     TRAVEL",
            "General,    GENERAL",
            "general,    GENERAL",
            "GENERAL,    GENERAL",
            "Food,       FOOD",
            "Business,   BUSINESS",
            "Academic,   ACADEMIC",
            "Technology, TECHNOLOGY",
            "Health,     HEALTH",
            "Sports,     SPORTS"
    })
    @DisplayName("fromString — регистронезависимо парсит value и name")
    void fromStringParsesCaseInsensitive(String input, Category expected) {
        assertThat(Category.fromString(input)).isEqualTo(expected);
    }

    /**
     * Проверяет: невалидные значения дают {@link UnsupportedCategoryException}.
     */
    @ParameterizedTest
    @ValueSource(strings = {"Unknown", "trvael", "foo", "random"})
    @DisplayName("fromString — неизвестное значение бросает UnsupportedCategoryException")
    void fromStringRejectsUnknownValues(String input) {
        assertThatThrownBy(() -> Category.fromString(input))
                .isInstanceOf(UnsupportedCategoryException.class);
    }

    /**
     * Проверяет: {@code null} и пустая/blank строка бросают исключение.
     */
    @Test
    @DisplayName("fromString — null/empty/blank бросает UnsupportedCategoryException")
    void fromStringRejectsNullAndBlank() {
        assertThatThrownBy(() -> Category.fromString(null))
                .isInstanceOf(UnsupportedCategoryException.class);
        assertThatThrownBy(() -> Category.fromString(""))
                .isInstanceOf(UnsupportedCategoryException.class);
        assertThatThrownBy(() -> Category.fromString("   "))
                .isInstanceOf(UnsupportedCategoryException.class);
    }
}
