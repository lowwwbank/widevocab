package com.betgroup.backend.exception_handling;

public class WordNotFoundException extends RuntimeException {
    public WordNotFoundException() {}
    public WordNotFoundException(String message) {
        super(message);
    }
}
