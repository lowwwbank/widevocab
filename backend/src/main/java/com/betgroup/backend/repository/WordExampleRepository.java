package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordExample;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий для работы с примерами использования слов.
 */
public interface WordExampleRepository extends JpaRepository<WordExample, Long> {
}
