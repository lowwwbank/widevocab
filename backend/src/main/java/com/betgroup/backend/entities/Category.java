package com.betgroup.backend.entities;

import com.betgroup.backend.exception_handling.UnsupportedCategoryException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Категория набора слов. Фиксированный whitelist.
 * В БД хранится имя константы ({@code .name()}), фронту отдаётся человекочитаемое
 * значение {@link #value} (например, {@code "Travel"}). Регистронезависимый парсинг на входе.
 */
@Schema(description = "Категория набора слов")
public enum Category {

    /** Общее. */
    GENERAL("General"),

    /** Путешествия. */
    TRAVEL("Travel"),

    /** Еда. */
    FOOD("Food"),

    /** Бизнес. */
    BUSINESS("Business"),

    /** Академический. */
    ACADEMIC("Academic"),

    /** Технологии. */
    TECHNOLOGY("Technology"),

    /** Здоровье. */
    HEALTH("Health"),

    /** Спорт. */
    SPORTS("Sports");

    private final String value;

    Category(String value) {
        this.value = value;
    }

    /**
     * Возвращает человекочитаемое значение категории для сериализации в JSON.
     *
     * @return значение в формате Capitalized (например, {@code "Travel"})
     */
    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * Регистронезависимый парсинг входной строки в константу.
     * Принимает как человекочитаемое значение ({@code "Travel"}), так и имя константы ({@code "TRAVEL"}),
     * в любом регистре.
     *
     * @param input входная строка из JSON или query-параметра
     * @return константа категории
     * @throws UnsupportedCategoryException при {@code null}, пустой строке или неизвестном значении
     */
    @JsonCreator
    public static Category fromString(String input) {
        if (input == null || input.isBlank()) {
            throw new UnsupportedCategoryException(input);
        }
        for (Category category : values()) {
            if (category.value.equalsIgnoreCase(input) || category.name().equalsIgnoreCase(input)) {
                return category;
            }
        }
        throw new UnsupportedCategoryException(input);
    }
}
