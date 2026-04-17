package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы с наборами слов.
 */
@Repository
public interface WordSetRepository extends JpaRepository<WordSet, Long> {

    /**
     * Возвращает все глобальные наборы (ownerId IS NULL) постранично,
     * отсортированные по дате создания (DESC).
     *
     * @param pageable параметры пагинации
     * @return страница глобальных наборов
     */
    @Query("SELECT ws FROM WordSet ws WHERE ws.ownerId IS NULL ORDER BY ws.createdAt DESC")
    Page<WordSet> findAllGlobal(Pageable pageable);
}
