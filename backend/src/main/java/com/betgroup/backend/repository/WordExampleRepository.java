package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordExample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы с примерами использования слов.
 */
@Repository
public interface WordExampleRepository extends JpaRepository<WordExample, Long> {
}
