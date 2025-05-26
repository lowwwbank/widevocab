package com.betgroup.backend.dtos;

import com.betgroup.backend.exception_handling.UnsupportedStateException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum WordState {
    NEW,
    STUDY,
    LEARNING,
    LEARNED;


    @JsonCreator
    public static WordState fromValue(String value) {
        for (WordState state : values()) {
            if (state.name().equalsIgnoreCase(value)) {
                return state;
            }
        }
        throw new UnsupportedStateException();
    }

    @JsonValue
    public String toValue() {
        return name().toLowerCase();
    }
}
