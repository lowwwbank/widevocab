package com.betgroup.backend.repository;

import com.betgroup.backend.entities.UserWordSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для учёта добавленных пользователем наборов слов.
 */
@Repository
public interface UserWordSetRepository extends JpaRepository<UserWordSet, Long> {

    /**
     * Возвращает количество пользователей, добавивших указанный набор.
     *
     * @param wordSetId идентификатор набора
     * @return число записей user_word_set для набора
     */
    long countByWordSetId(Long wordSetId);

    /**
     * Проверяет наличие факта добавления набора пользователем.
     *
     * @param userId    идентификатор пользователя
     * @param wordSetId идентификатор набора
     * @return {@code true}, если запись существует
     */
    boolean existsByUserIdAndWordSetId(Long userId, Long wordSetId);

    /**
     * Возвращает запись факта добавления набора пользователем.
     *
     * @param userId    идентификатор пользователя
     * @param wordSetId идентификатор набора
     * @return Optional с записью или пустой
     */
    Optional<UserWordSet> findByUserIdAndWordSetId(Long userId, Long wordSetId);

    /**
     * Возвращает все факты добавления наборов для пользователя.
     *
     * @param userId идентификатор пользователя
     * @return список записей
     */
    List<UserWordSet> findByUserId(Long userId);
}
