package com.betgroup.backend.repository;

import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.WordSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    /**
     * Возвращает глобальные наборы для языковой пары пользователя с опциональными фильтрами.
     * Параметры {@code difficulty} и {@code category} могут быть {@code null} — фильтр не применяется.
     *
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @param difficulty     сложность или {@code null}
     * @param category       категория или {@code null}
     * @param pageable       параметры пагинации
     * @return страница наборов, отсортированных по дате создания (DESC)
     */
    @Query("""
            SELECT ws FROM WordSet ws
            WHERE ws.ownerId IS NULL
              AND ws.studyLanguage = :studyLanguage
              AND ws.nativeLanguage = :nativeLanguage
              AND (:difficulty IS NULL OR ws.difficulty = :difficulty)
              AND (:category IS NULL OR ws.category = :category)
            ORDER BY ws.createdAt DESC
            """)
    Page<WordSet> findGlobalSets(
            @Param("studyLanguage") String studyLanguage,
            @Param("nativeLanguage") String nativeLanguage,
            @Param("difficulty") Difficulty difficulty,
            @Param("category") String category,
            Pageable pageable);
}
