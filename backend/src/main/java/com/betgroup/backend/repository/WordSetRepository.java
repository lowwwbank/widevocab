package com.betgroup.backend.repository;

import com.betgroup.backend.entities.Category;
import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.WordSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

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
     * Списки {@code difficulties} и {@code categories} могут быть {@code null} или пустыми —
     * в этом случае соответствующий фильтр не применяется. Несколько значений внутри одного
     * списка объединяются через {@code IN} (OR). Между списками — пересечение (AND).
     *
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @param difficulties   список сложностей или {@code null}/empty
     * @param categories     список категорий или {@code null}/empty
     * @param pageable       параметры пагинации
     * @return страница наборов, отсортированных по дате создания (DESC)
     */
    @Query("""
            SELECT ws FROM WordSet ws
            WHERE ws.ownerId IS NULL
              AND ws.studyLanguage = :studyLanguage
              AND ws.nativeLanguage = :nativeLanguage
              AND (:#{#difficulties == null or #difficulties.isEmpty()} = true OR ws.difficulty IN :difficulties)
              AND (:#{#categories == null or #categories.isEmpty()} = true OR ws.category IN :categories)
            ORDER BY ws.createdAt DESC
            """)
    Page<WordSet> findGlobalSets(
            @Param("studyLanguage") String studyLanguage,
            @Param("nativeLanguage") String nativeLanguage,
            @Param("difficulties") List<Difficulty> difficulties,
            @Param("categories") List<Category> categories,
            Pageable pageable);
}
