package com.betgroup.backend.dtos;

import com.betgroup.backend.exception_handling.UnsupportedStateException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Перечисление состояний изучения слова.
 */
@Schema(description = "Состояние изучения слова: NEW, STUDY, LEARNING, LEARNED")
public enum WordState {
    NEW,
    STUDY,
    LEARNING,
    LEARNED;

    /**
     * Создаёт состояние слова из строкового значения (без учёта регистра).
     *
     * @param value строковое представление состояния
     * @return соответствующее значение перечисления
     */
    @JsonCreator
    public static WordState fromValue(String value) {
        for (WordState state : values()) {
            if (state.name().equalsIgnoreCase(value)) {
                return state;
            }
        }
        throw new UnsupportedStateException();
    }

    /**
     * Возвращает строковое представление состояния в нижнем регистре.
     *
     * @return строковое значение состояния
     */
    @JsonValue
    public String toValue() {
        return name().toLowerCase();
    }
}
