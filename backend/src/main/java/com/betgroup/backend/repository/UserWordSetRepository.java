package com.betgroup.backend.repository;

import com.betgroup.backend.entities.UserWordSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для учёта добавленных пользователем наборов слов.
 */
@Repository
public interface UserWordSetRepository extends JpaRepository<UserWordSet, Long> {
}
