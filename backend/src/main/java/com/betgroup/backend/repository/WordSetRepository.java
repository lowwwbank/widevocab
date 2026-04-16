package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы с наборами слов.
 */
@Repository
public interface WordSetRepository extends JpaRepository<WordSet, Long> {
}
