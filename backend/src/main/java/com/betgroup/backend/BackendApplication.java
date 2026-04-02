package com.betgroup.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа в приложение WideVocab.
 */
@SpringBootApplication
public class BackendApplication {

    /**
     * Запускает Spring Boot приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}
}
